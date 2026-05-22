package view;

import controller.AdminController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import model.Admin;
import model.Book;
import model.Member;
import model.Transaction;
import view.util.UiStyles;

public class AdminDashboardView extends JFrame {

    private final AdminController controller;
    private DefaultTableModel bookModel;
    private DefaultTableModel memberModel;
    private DefaultTableModel transactionModel;
    private JTable tblBooks;
    private JTable tblMembers;
    private JTable tblTransactions;

    private JTextField txtBookId;
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JTextField txtPublisher;
    private JTextField txtStock;
    private JTextField txtStatus;

    private JTextField txtMemberUserId;
    private JTextField txtMemberId;
    private JTextField txtUsername;
    private JTextField txtPassword;
    private JTextField txtFullName;
    private JTextField txtFine;

    public AdminDashboardView(AdminController controller) {
        this.controller = controller;
        initComponents();
    }

    private void initComponents() {
        Admin admin = controller.getAdmin();
        setTitle(admin.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel lblHeader = new JLabel("Dashboard Administrator - " + admin.getFullName());
        lblHeader.setFont(UiStyles.TITLE_FONT);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(lblHeader, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manajemen Buku", buildBookPanel());
        tabs.addTab("Manajemen Anggota", buildMemberPanel());
        tabs.addTab("Log Transaksi", buildTransactionPanel());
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

    private JPanel buildBookPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        bookModel = new DefaultTableModel(
                new String[]{"ID", "Judul", "Penulis", "Penerbit", "Stok", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBooks = new JTable(bookModel);
        UiStyles.styleTable(tblBooks);
        tblBooks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillBookFormFromTable();
            }
        });
        panel.add(new JScrollPane(tblBooks), BorderLayout.CENTER);
        panel.add(buildBookForm(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBookForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Buku"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtBookId = new JTextField(6);
        txtBookId.setEditable(false);
        txtTitle = new JTextField(18);
        txtAuthor = new JTextField(14);
        txtPublisher = new JTextField(14);
        txtStock = new JTextField(6);
        txtStatus = new JTextField(10);
        txtStatus.setText("AVAILABLE");

        addField(form, gbc, 0, 0, "ID", txtBookId);
        addField(form, gbc, 1, 0, "Judul", txtTitle);
        addField(form, gbc, 2, 0, "Penulis", txtAuthor);
        addField(form, gbc, 0, 1, "Penerbit", txtPublisher);
        addField(form, gbc, 1, 1, "Stok", txtStock);
        addField(form, gbc, 2, 1, "Status", txtStatus);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan");
        styleBtn(btnAdd);
        styleBtn(btnUpdate);
        styleBtn(btnDelete);

        btnAdd.addActionListener(e -> saveBook(false));
        btnUpdate.addActionListener(e -> saveBook(true));
        btnDelete.addActionListener(e -> {
            String idText = txtBookId.getText().trim();
            if (idText.isEmpty()) {
                return;
            }
            controller.deleteBook(Integer.parseInt(idText));
            clearBookForm();
        });
        btnClear.addActionListener(e -> clearBookForm());

        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        form.add(actions, gbc);
        return form;
    }

    private JPanel buildMemberPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        memberModel = new DefaultTableModel(
                new String[]{"User ID", "Member ID", "Username", "Nama", "Denda"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblMembers = new JTable(memberModel);
        UiStyles.styleTable(tblMembers);
        tblMembers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillMemberFormFromTable();
            }
        });
        panel.add(new JScrollPane(tblMembers), BorderLayout.CENTER);
        panel.add(buildMemberForm(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMemberForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Anggota"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMemberUserId = new JTextField(6);
        txtMemberUserId.setEditable(false);
        txtMemberId = new JTextField(10);
        txtUsername = new JTextField(12);
        txtPassword = new JTextField(12);
        txtFullName = new JTextField(16);
        txtFine = new JTextField(8);
        txtFine.setText("0");

        addField(form, gbc, 0, 0, "User ID", txtMemberUserId);
        addField(form, gbc, 1, 0, "Member ID", txtMemberId);
        addField(form, gbc, 2, 0, "Username", txtUsername);
        addField(form, gbc, 0, 1, "Password", txtPassword);
        addField(form, gbc, 1, 1, "Nama Lengkap", txtFullName);
        addField(form, gbc, 2, 1, "Denda", txtFine);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan");
        styleBtn(btnAdd);
        styleBtn(btnUpdate);
        styleBtn(btnDelete);

        btnAdd.addActionListener(e -> saveMember(false));
        btnUpdate.addActionListener(e -> saveMember(true));
        btnDelete.addActionListener(e -> {
            String id = txtMemberUserId.getText().trim();
            if (!id.isEmpty()) {
                controller.deleteMember(Integer.parseInt(id));
                clearMemberForm();
            }
        });
        btnClear.addActionListener(e -> clearMemberForm());

        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        form.add(actions, gbc);
        return form;
    }

    private JPanel buildTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        transactionModel = new DefaultTableModel(
                new String[]{"ID", "Anggota", "Buku", "Pinjam", "Kembali", "Status", "Denda"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransactions = new JTable(transactionModel);
        UiStyles.styleTable(tblTransactions);
        panel.add(new JScrollPane(tblTransactions), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnReturn = new JButton("Proses Pengembalian");
        JButton btnTxt = new JButton("Export TXT");
        JButton btnCsv = new JButton("Export CSV");
        JButton btnPdf = new JButton("Export PDF");
        styleBtn(btnReturn);
        styleBtn(btnTxt);
        styleBtn(btnCsv);
        styleBtn(btnPdf);

        btnReturn.addActionListener(e -> {
            int row = tblTransactions.getSelectedRow();
            if (row < 0) {
                return;
            }
            int txId = (int) transactionModel.getValueAt(row, 0);
            String status = String.valueOf(transactionModel.getValueAt(row, 5));
            if ("RETURNED".equalsIgnoreCase(status)) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Transaksi sudah dikembalikan.", "Info",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String fine = javax.swing.JOptionPane.showInputDialog(this,
                    "Masukkan denda (Rp):", "0");
            if (fine != null) {
                controller.returnTransaction(txId, fine);
            }
        });
        btnTxt.addActionListener(e -> controller.exportReport("TXT"));
        btnCsv.addActionListener(e -> controller.exportReport("CSV"));
        btnPdf.addActionListener(e -> controller.exportReport("PDF"));

        actions.add(btnReturn);
        actions.add(btnTxt);
        actions.add(btnCsv);
        actions.add(btnPdf);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    public void loadBooks(List<Book> books) {
        bookModel.setRowCount(0);
        for (Book b : books) {
            bookModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(),
                    b.getPublisher(), b.getStock(), b.getStatus()
            });
        }
    }

    public void loadMembers(List<Member> members) {
        memberModel.setRowCount(0);
        for (Member m : members) {
            memberModel.addRow(new Object[]{
                    m.getId(), m.getMemberId(), m.getUsername(),
                    m.getFullName(), m.getFineAmount()
            });
        }
    }

    public void loadTransactions(List<Transaction> transactions) {
        transactionModel.setRowCount(0);
        for (Transaction t : transactions) {
            transactionModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getMemberName(),
                    t.getBookTitle(),
                    t.getBorrowDate(),
                    t.getReturnDate() != null ? t.getReturnDate() : "-",
                    t.getStatus(),
                    t.getFine()
            });
        }
    }

    private void saveBook(boolean isUpdate) {
        try {
            Book book = new Book();
            if (isUpdate && !txtBookId.getText().trim().isEmpty()) {
                book.setId(Integer.parseInt(txtBookId.getText().trim()));
            }
            book.setTitle(txtTitle.getText());
            book.setAuthor(txtAuthor.getText());
            book.setPublisher(txtPublisher.getText());
            book.setStock(Integer.parseInt(txtStock.getText().trim()));
            book.setStatus(txtStatus.getText());
            controller.saveBook(book, isUpdate);
            if (!isUpdate) {
                clearBookForm();
            }
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Stok harus berupa angka.", "Validasi",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Validasi",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private void saveMember(boolean isUpdate) {
        try {
            Member member = new Member();
            if (isUpdate && !txtMemberUserId.getText().trim().isEmpty()) {
                member.setId(Integer.parseInt(txtMemberUserId.getText().trim()));
            }
            member.setMemberId(txtMemberId.getText());
            member.setUsername(txtUsername.getText());
            member.setFullName(txtFullName.getText());
            member.setFineAmount(Double.parseDouble(txtFine.getText().trim()));
            String password = txtPassword.getText();
            if (!isUpdate && password.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Password wajib diisi untuk anggota baru.", "Validasi",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (password.isEmpty()) {
                password = "member123";
            }
            controller.saveMember(member, password, isUpdate);
            if (!isUpdate) {
                clearMemberForm();
            }
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Denda harus berupa angka.", "Validasi",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Validasi",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fillBookFormFromTable() {
        int row = tblBooks.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtBookId.setText(String.valueOf(bookModel.getValueAt(row, 0)));
        txtTitle.setText(String.valueOf(bookModel.getValueAt(row, 1)));
        txtAuthor.setText(String.valueOf(bookModel.getValueAt(row, 2)));
        txtPublisher.setText(String.valueOf(bookModel.getValueAt(row, 3)));
        txtStock.setText(String.valueOf(bookModel.getValueAt(row, 4)));
        txtStatus.setText(String.valueOf(bookModel.getValueAt(row, 5)));
    }

    private void fillMemberFormFromTable() {
        int row = tblMembers.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtMemberUserId.setText(String.valueOf(memberModel.getValueAt(row, 0)));
        txtMemberId.setText(String.valueOf(memberModel.getValueAt(row, 1)));
        txtUsername.setText(String.valueOf(memberModel.getValueAt(row, 2)));
        txtFullName.setText(String.valueOf(memberModel.getValueAt(row, 3)));
        txtFine.setText(String.valueOf(memberModel.getValueAt(row, 4)));
        txtPassword.setText("");
    }

    private void clearBookForm() {
        txtBookId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtPublisher.setText("");
        txtStock.setText("");
        txtStatus.setText("AVAILABLE");
    }

    private void clearMemberForm() {
        txtMemberUserId.setText("");
        txtMemberId.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullName.setText("");
        txtFine.setText("0");
    }

    private void addField(JPanel form, GridBagConstraints gbc, int x, int y,
                          String label, JTextField field) {
        gbc.gridx = x;
        gbc.gridy = y * 2;
        gbc.gridwidth = 1;
        form.add(new JLabel(label), gbc);
        gbc.gridy = y * 2 + 1;
        form.add(field, gbc);
    }

    private void styleBtn(JButton btn) {
        btn.setBackground(UiStyles.PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
    }
}
