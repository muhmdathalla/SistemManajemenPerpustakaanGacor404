package controller;

import java.util.List;
import javax.swing.JOptionPane;
import model.Admin;
import model.Book;
import model.Member;
import model.Transaction;
import report.ReportGenerator;
import repository.BookRepository;
import repository.BookRepositoryImpl;
import repository.TransactionRepository;
import repository.TransactionRepositoryImpl;
import repository.UserRepository;
import repository.UserRepositoryImpl;
import view.AdminDashboardView;

public class AdminController {

    private final Admin admin;
    private AdminDashboardView view;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final ReportGenerator reportGenerator;

    public AdminController(Admin admin) {
        this.admin = admin;
        this.bookRepository = new BookRepositoryImpl();
        this.userRepository = new UserRepositoryImpl();
        this.transactionRepository = new TransactionRepositoryImpl();
        this.reportGenerator = new ReportGenerator();
    }

    public void setView(AdminDashboardView view) {
        this.view = view;
        refreshAll();
    }

    public Admin getAdmin() {
        return admin;
    }

    public void refreshAll() {
        if (view == null) {
            return;
        }
        view.loadBooks(bookRepository.findAll());
        view.loadMembers(userRepository.findAllMembers());
        view.loadTransactions(transactionRepository.findAll());
    }

    public void saveBook(Book book, boolean isUpdate) {
        try {
            boolean success = isUpdate ? bookRepository.update(book) : bookRepository.insert(book);
            if (success) {
                admin.logAdminAction(isUpdate ? "Update buku" : "Tambah buku");
                JOptionPane.showMessageDialog(view, "Data buku berhasil disimpan.", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menyimpan data buku.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void deleteBook(int bookId) {
        if (bookRepository.delete(bookId)) {
            admin.logAdminAction("Hapus buku ID " + bookId);
            JOptionPane.showMessageDialog(view, "Buku berhasil dihapus.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menghapus buku.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void saveMember(Member member, String password, boolean isUpdate) {
        try {
            if (userRepository.usernameExists(member.getUsername(), isUpdate ? member.getId() : 0)) {
                JOptionPane.showMessageDialog(view, "Username sudah digunakan.", "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean success = isUpdate
                    ? userRepository.updateMember(member, password)
                    : userRepository.insertMember(member, password);
            if (success) {
                admin.logAdminAction(isUpdate ? "Update anggota" : "Tambah anggota");
                JOptionPane.showMessageDialog(view, "Data anggota berhasil disimpan.", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menyimpan data anggota.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void deleteMember(int userId) {
        if (userRepository.deleteMember(userId)) {
            admin.logAdminAction("Hapus anggota ID " + userId);
            JOptionPane.showMessageDialog(view, "Anggota berhasil dihapus.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menghapus anggota.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void returnTransaction(int transactionId, String fineText) {
        try {
            double fine = fineText == null || fineText.trim().isEmpty() ? 0 : Double.parseDouble(fineText.trim());
            if (fine < 0) {
                throw new IllegalArgumentException("Denda tidak boleh negatif.");
            }
            if (transactionRepository.returnBook(transactionId, fine)) {
                admin.logAdminAction("Pengembalian transaksi " + transactionId);
                JOptionPane.showMessageDialog(view, "Buku berhasil dikembalikan.", "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal memproses pengembalian.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Denda harus berupa angka.", "Validasi",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Validasi",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public void exportReport(String format) {
        List<Transaction> transactions = transactionRepository.findAll();
        if (transactions.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Tidak ada data transaksi untuk diekspor.",
                    "Laporan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        reportGenerator.exportTransactions(view, transactions, format);
    }
}
