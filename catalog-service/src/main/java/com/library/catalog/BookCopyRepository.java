package com.library.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.transaction.annotation.Transactional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    List<BookCopy> findByBook_Id(Long bookId);

    @Transactional
    @Modifying
    @Query("update BookCopy c set c.status = :to where c.id = :id and c.status = :from")
    int changeStatus(Long id, BookCopy.Status from, BookCopy.Status to);
}