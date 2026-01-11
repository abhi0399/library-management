package com.library.management.repository;

import com.library.management.dto.TransactionStatus;
import com.library.management.entity.LibraryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LibraryTransactionRepository extends JpaRepository<LibraryTransaction, Long> {
    List<LibraryTransaction> findByUserId(Long userId);
    List<LibraryTransaction> findByBookId(Long bookId);
//    List<LibraryTransaction> findByStatus(TransactionStatus status);
    Optional<LibraryTransaction> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, TransactionStatus status);
    List<LibraryTransaction> findByDueDateBeforeAndStatus(LocalDate date, TransactionStatus status);
}
