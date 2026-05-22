package model;

import java.time.LocalDate;

/**
 * Entitas transaksi peminjaman / pengembalian buku.
 */
public class Transaction {

    private int transactionId;
    private int memberId;
    private int bookId;
    private String memberName;
    private String bookTitle;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private String status;
    private double fine;

    public Transaction() {
        this.status = "BORROWED";
        this.fine = 0;
    }

    public Transaction(int transactionId, int memberId, int bookId,
                       LocalDate borrowDate, LocalDate returnDate,
                       String status, double fine) {
        this.transactionId = transactionId;
        this.memberId = memberId;
        this.bookId = bookId;
        setBorrowDate(borrowDate);
        setReturnDate(returnDate);
        setStatus(status);
        setFine(fine);
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        if (borrowDate == null) {
            throw new IllegalArgumentException("Tanggal pinjam wajib diisi.");
        }
        this.borrowDate = borrowDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status transaksi tidak boleh kosong.");
        }
        this.status = status.trim().toUpperCase();
    }

    public double getFine() {
        return fine;
    }

    public void setFine(double fine) {
        if (fine < 0) {
            throw new IllegalArgumentException("Denda tidak boleh negatif.");
        }
        this.fine = fine;
    }
}
