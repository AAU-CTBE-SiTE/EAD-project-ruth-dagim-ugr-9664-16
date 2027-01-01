package com.library.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai")
public class AssistantController {
    record Question(@NotBlank @Size(max = 300) String question) {}
    record Answer(String answer) {}

    private static final String RULES = """
            You are a library assistant. Answer in one or two short sentences.
            Use only the loans listed in the user's message.
            RESERVED means waiting for pickup. BORROWED means the member has the book.
            When you name a borrowed book, always give its due date.
            If the answer is not in the list, say you do not know.
            """;

    private final ChatClient chat;
    private final LoanClient loans;
    private final CatalogClient catalog;

    public AssistantController(ChatClient.Builder builder, LoanClient loans, CatalogClient catalog) {
        this.chat = builder.build();
        this.loans = loans;
        this.catalog = catalog;
    }

    @PostMapping("/ask")
    public Answer ask(@Valid @RequestBody Question request,
                      @RequestHeader("Authorization") String token) {
        try {
            String message = "My loans:\n" + myLoans(token) + "\nQuestion: " + request.question();
            return new Answer(chat.prompt().system(RULES).user(message).call().content());
        } catch (RuntimeException e) {
            System.out.println("Assistant failed: " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The assistant is not available right now");
        }
    }

    // turn the member's current loans into simple text for the AI
    private String myLoans(String token) {
        String text = "";
        for (var loan : loans.mine(token, 20, "id,desc").content()) {
            boolean owesFine = loan.fine() > 0 && !loan.finePaid();
            if (loan.status().equals("RETURNED") && !owesFine) continue;   // finished loan, skip it

            text += "- " + catalog.copy(loan.copyId(), token).title() + ": " + loan.status();
            if (loan.status().equals("BORROWED")) {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), loan.dueDate());
                text += ", due " + loan.dueDate();
                text += days < 0 ? ", OVERDUE by " + (-days) + " days" : ", " + days + " days left";
            }
            if (owesFine) text += ", unpaid fine " + loan.fine() + " birr";
            text += "\n";
        }
        return text.isEmpty() ? "none" : text;
    }
}