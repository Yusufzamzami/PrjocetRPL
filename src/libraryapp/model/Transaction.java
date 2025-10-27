package libraryapp.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Transaction implements Serializable {
    private String id;
    private String memberId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate returnDate; // nullable
    private boolean damaged;
    private int fine; // in rupiah

    public Transaction(String memberId, String bookId, LocalDate borrowDate) {
        this.id = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.returnDate = null;
        this.damaged = false;
        this.fine = 0;
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isDamaged() { return damaged; }
    public int getFine() { return fine; }

    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setDamaged(boolean damaged) { this.damaged = damaged; }
    public void setFine(int fine) { this.fine = fine; }
}
