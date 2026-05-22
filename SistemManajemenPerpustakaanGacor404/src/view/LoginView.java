package view;

import controller.AuthController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import view.util.UiStyles;

public class LoginView extends JFrame {

    private final AuthController authController;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginView() {
        this.authController = new AuthController();
        this.authController.setLoginView(this);
        initComponents();
    }

    private void initComponents() {
        setTitle("Login - Sistem Manajemen Perpustakaan Digital Gacor404");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(480, 360));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UiStyles.PRIMARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel lblTitle = new JLabel("Perpustakaan Digital Gacor404", SwingConstants.CENTER);
        lblTitle.setFont(UiStyles.TITLE_FONT);
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSubtitle = new JLabel("Silakan masuk dengan akun Admin atau Member", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(219, 234, 254));
        headerPanel.add(lblTitle, BorderLayout.CENTER);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UiStyles.LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lblUser, gbc);

        txtUsername = new JTextField(20);
        txtUsername.setToolTipText("Masukkan username");
        gbc.gridy = 1;
        formPanel.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UiStyles.LABEL_FONT);
        gbc.gridy = 2;
        formPanel.add(lblPass, gbc);

        txtPassword = new JPasswordField(20);
        txtPassword.setToolTipText("Masukkan password");
        gbc.gridy = 3;
        formPanel.add(txtPassword, gbc);

        JButton btnLogin = new JButton("Masuk");
        btnLogin.setBackground(UiStyles.PRIMARY);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(e -> doLogin());
        gbc.gridy = 4;
        gbc.insets = new Insets(16, 8, 8, 8);
        formPanel.add(btnLogin, gbc);

        add(formPanel, BorderLayout.CENTER);

        JLabel lblHint = new JLabel(
                "<html><center>Demo: admin/admin123 &nbsp;|&nbsp; ridho/member123</center></html>",
                SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(Color.GRAY);
        lblHint.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        add(lblHint, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        authController.login(
                txtUsername.getText(),
                new String(txtPassword.getPassword())
        );
    }
}
