package smartlibrary.entity;

import java.time.LocalDate;

public class Transaction {
    private int transactionId;
    private int bookId;
    private int memberId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;

    public Transaction(int transactionId, int bookId, int memberId,
                       LocalDate borrowDate, LocalDate dueDate) {
        this.transactionId = transactionId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.fine = 0.0;
    }

    public Transaction(int transactionId, int bookId, int memberId,
                       LocalDate borrowDate, LocalDate dueDate,
                       LocalDate returnDate, double fine) {
        this(transactionId, bookId, memberId, borrowDate, dueDate);
        this.returnDate = returnDate;
        this.fine = fine;
    }

    public int getTransactionId() { return transactionId; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }

    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setFine(double fine) { this.fine = fine; }

    public boolean isActive() { return returnDate == null; }

    @Override
    public String toString() {
        return "TxID: " + transactionId + " | BookID: " + bookId
                + " | MemberID: " + memberId + " | Borrowed: " + borrowDate
                + " | Due: " + dueDate
                + " | Returned: " + (returnDate != null ? returnDate : "Not yet")
                + " | Fine: RM " + String.format("%.2f", fine);
    }
}
