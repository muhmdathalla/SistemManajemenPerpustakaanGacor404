package view;

import controller.MemberController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Book;
import model.Member;
import model.Transaction;
import view.util.UiStyles;

public class MemberDashboardView extends JFrame {

    private final MemberController controller;
    private DefaultTableModel catalogModel;
    private DefaultTableModel historyModel;
    private JTable tblCatalog;
    private JTextField txtSearch;
    private JLabel lblMemberInfo;

    public MemberDashboardView(MemberController controller) {
        this.controller = controller;
        initComponents();
    }

    private void initComponents() {
        Member member = controller.getMember();
        setTitle("Dashboard Anggota - " + member.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        lblMemberInfo = new JLabel();
        lblMemberInfo.setFont(UiStyles.TITLE_FONT);
        lblMemberInfo.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        updateMemberInfo(member);
        add(lblMemberInfo, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Katalog Buku", buildCatalogPanel());
        tabs.addTab("Riwayat Peminjaman", buildHistoryPanel());
        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Keluar");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });
        bottom.add(btnLogout);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel buildCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Cari buku:"));
        txtSearch = new JTextField(28);
        txtSearch.setToolTipText("Ketik judul, penulis, atau penerbit...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                controller.refreshCatalog(txtSearch.getText());
            }
        });
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> controller.refreshCatalog(txtSearch.getText()));
        searchPanel.add(txtSearch);
        searchPanel.add(btnRefresh);
        panel.add(searchPanel, BorderLayout.NORTH);

        catalogModel = new DefaultTableModel(
                new String[]{"ID", "Judul", "Penulis", "Penerbit", "Stok", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCatalog = new JTable(catalogModel);
        UiStyles.styleTable(tblCatalog);
        panel.add(new JScrollPane(tblCatalog), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBorrow = new JButton("Pinjam Buku Terpilih");
        btnBorrow.setBackground(UiStyles.PRIMARY);
        btnBorrow.setForeground(Color.WHITE);
        btnBorrow.setFocusPainted(false);
        btnBorrow.addActionListener(e -> {
            int row = tblCatalog.getSelectedRow();
            if (row < 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Pilih buku dari tabel terlebih dahulu.", "Peringatan",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            int bookId = (int) catalogModel.getValueAt(row, 0);
            controller.borrowBook(bookId);
        });
        actions.add(btnBorrow);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        historyModel = new DefaultTableModel(
                new String[]{"ID", "Buku", "Tgl Pinjam", "Tgl Kembali", "Status", "Denda"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblHistory = new JTable(historyModel);
        UiStyles.styleTable(tblHistory);
        panel.add(new JScrollPane(tblHistory), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Riwayat");
        btnRefresh.addActionListener(e -> controller.refreshHistory());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnRefresh);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    public void loadBooks(List<Book> books) {
        catalogModel.setRowCount(0);
        for (Book b : books) {
            catalogModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(),
                    b.getPublisher(), b.getStock(), b.getStatus()
            });
        }
    }

    public void loadHistory(List<Transaction> transactions) {
        historyModel.setRowCount(0);
        for (Transaction t : transactions) {
            historyModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getBookTitle(),
                    t.getBorrowDate(),
                    t.getReturnDate() != null ? t.getReturnDate() : "-",
                    t.getStatus(),
                    t.getFine()
            });
        }
    }

    public void updateMemberInfo(Member member) {
        lblMemberInfo.setText(String.format(
                "%s | %s | Member ID: %s | Denda: Rp %.0f",
                member.getFullName(),
                member.displayRole(),
                member.getMemberId(),
                member.getFineAmount()
        ));
    }

    public String getCurrentSearchKeyword() {
        return txtSearch.getText();
    }
}
