package com.library.management.service;

import com.library.management.dto.TransactionStatus;
import com.library.management.dto.request.IssueBookRequest;
import com.library.management.dto.response.LibraryTransactionResponse;
import com.library.management.entity.Book;
import com.library.management.entity.LibraryTransaction;
import com.library.management.entity.User;
import com.library.management.repository.BookRepository;
import com.library.management.repository.LibraryTransactionRepository;
import com.library.management.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibraryService {

    private static final Logger logger = LoggerFactory.getLogger(LibraryService.class);

    @Autowired
    private LibraryTransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookService bookService;

    @Autowired
    private AuditService auditService;

    @Transactional
    public LibraryTransactionResponse issueBook(IssueBookRequest request, String performedBy) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + request.getBookId()));

        if (!bookService.isBookAvailable(request.getBookId())) {
            throw new RuntimeException("Book is not available");
        }

        // Check if user already has this book issued
        if (transactionRepository.findByUserIdAndBookIdAndStatus(
                request.getUserId(), request.getBookId(), TransactionStatus.ISSUED).isPresent()) {
            throw new RuntimeException("User already has this book issued");
        }

        LibraryTransaction transaction = new LibraryTransaction();
        transaction.setUser(user);
        transaction.setBook(book);
        transaction.setIssueDate(LocalDate.now());
        transaction.setDueDate(LocalDate.now().plusDays(request.getDaysToReturn()));
        transaction.setStatus(TransactionStatus.ISSUED);

        transaction = transactionRepository.save(transaction);

        // Decrease available copies
        bookService.decreaseAvailableCopies(request.getBookId());

        auditService.logAction("BOOK_ISSUED", performedBy, 
                "Book ID " + book.getId() + " issued to User ID " + user.getId(), 
                "LIBRARY_TRANSACTION", transaction.getId());

        logger.info("Book issued: Book ID {} to User ID {}", book.getId(), user.getId());

        return mapToResponse(transaction);
    }

    @Transactional
    public LibraryTransactionResponse returnBook(Long transactionId, String performedBy) {
        LibraryTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + transactionId));

        if (transaction.getStatus() == TransactionStatus.RETURNED) {
            throw new RuntimeException("Book already returned");
        }

        transaction.setReturnDate(LocalDate.now());
        transaction.setStatus(TransactionStatus.RETURNED);

        transaction = transactionRepository.save(transaction);

        // Increase available copies
        bookService.increaseAvailableCopies(transaction.getBook().getId());

        auditService.logAction("BOOK_RETURNED", performedBy, 
                "Book ID " + transaction.getBook().getId() + " returned by User ID " + transaction.getUser().getId(), 
                "LIBRARY_TRANSACTION", transaction.getId());

        logger.info("Book returned: Transaction ID {}", transactionId);

        return mapToResponse(transaction);
    }

    public LibraryTransactionResponse getTransactionById(Long id) {
        LibraryTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + id));
        return mapToResponse(transaction);
    }

    public List<LibraryTransactionResponse> getTransactionsByUserId(Long userId) {
        List<LibraryTransaction> transactions = transactionRepository.findByUserId(userId);
        return transactions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<LibraryTransactionResponse> getTransactionsByBookId(Long bookId) {
        List<LibraryTransaction> transactions = transactionRepository.findByBookId(bookId);
        return transactions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public Page<LibraryTransactionResponse> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable).map(this::mapToResponse);
    }

    public List<LibraryTransactionResponse> getOverdueTransactions() {
        List<LibraryTransaction> transactions = transactionRepository.findByDueDateBeforeAndStatus(
                LocalDate.now(), TransactionStatus.ISSUED);
        return transactions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional
    public void markOverdueTransactions() {
        List<LibraryTransaction> overdueTransactions = transactionRepository.findByDueDateBeforeAndStatus(
                LocalDate.now(), TransactionStatus.ISSUED);
        
        overdueTransactions.forEach(transaction -> {
            transaction.setStatus(TransactionStatus.OVERDUE);
            transactionRepository.save(transaction);
        });

        logger.info("Marked {} transactions as overdue", overdueTransactions.size());
    }

    private LibraryTransactionResponse mapToResponse(LibraryTransaction transaction) {
        return new LibraryTransactionResponse(
                transaction.getId(),
                transaction.getUser().getId(),
                transaction.getUser().getName(),
                transaction.getBook().getId(),
                transaction.getBook().getTitle(),
                transaction.getIssueDate(),
                transaction.getDueDate(),
                transaction.getReturnDate(),
                transaction.getStatus(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }
}
