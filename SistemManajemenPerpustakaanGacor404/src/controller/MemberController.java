package controller;

import java.util.List;
import javax.swing.JOptionPane;
import model.Book;
import model.Member;
import model.Transaction;
import repository.BookRepository;
import repository.BookRepositoryImpl;
import repository.TransactionRepository;
import repository.TransactionRepositoryImpl;
import view.MemberDashboardView;

public class MemberController {

    private final Member member;
    private MemberDashboardView view;
    private final BookRepository bookRepository;
    private final TransactionRepository transactionRepository;

    public MemberController(Member member) {
        this.member = member;
        this.bookRepository = new BookRepositoryImpl();
        this.transactionRepository = new TransactionRepositoryImpl();
    }

    public void setView(MemberDashboardView view) {
        this.view = view;
        refreshCatalog("");
        refreshHistory();
    }

    public Member getMember() {
        return member;
    }

    public void refreshCatalog(String keyword) {
        if (view == null) {
            return;
        }
        List<Book> books = keyword == null || keyword.trim().isEmpty()
                ? bookRepository.findAll()
                : bookRepository.searchByKeyword(keyword.trim());
        view.loadBooks(books);
    }

    public void refreshHistory() {
        if (view == null) {
            return;
        }
        List<Transaction> history = transactionRepository.findByMemberId(member.getId());
        member.clearBorrowingHistory();
        history.forEach(member::addTransaction);
        view.loadHistory(history);
        view.updateMemberInfo(member);
    }

    public void borrowBook(int bookId) {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            JOptionPane.showMessageDialog(view, "Buku tidak ditemukan.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!book.isAvailable()) {
            JOptionPane.showMessageDialog(view, "Stok buku habis atau tidak tersedia.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view,
                "Pinjam buku \"" + book.getTitle() + "\"?",
                "Konfirmasi Peminjaman",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (transactionRepository.borrowBook(member.getId(), bookId)) {
            JOptionPane.showMessageDialog(view, "Peminjaman berhasil.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshCatalog(view.getCurrentSearchKeyword());
            refreshHistory();
        } else {
            JOptionPane.showMessageDialog(view, "Peminjaman gagal. Periksa stok buku.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
