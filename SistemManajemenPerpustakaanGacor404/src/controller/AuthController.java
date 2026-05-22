package controller;

import config.DatabaseConnection;
import javax.swing.JOptionPane;
import model.Admin;
import model.Member;
import model.User;
import repository.UserRepository;
import repository.UserRepositoryImpl;
import view.AdminDashboardView;
import view.LoginView;
import view.MemberDashboardView;

public class AuthController {

    private final UserRepository userRepository;
    private LoginView loginView;

    public AuthController() {
        this.userRepository = new UserRepositoryImpl();
    }

    public void setLoginView(LoginView loginView) {
        this.loginView = loginView;
    }

    public void login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginView,
                    "Username dan password wajib diisi.",
                    "Validasi Login",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!DatabaseConnection.getInstance().testConnection()) {
            JOptionPane.showMessageDialog(loginView,
                    "Tidak dapat terhubung ke database MySQL.",
                    "Koneksi Gagal",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = userRepository.authenticate(username.trim(), password);
            if (user == null) {
                JOptionPane.showMessageDialog(loginView,
                        "Username atau password salah.",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(loginView,
                    "Selamat datang, " + user.getFullName() + "!\nPeran: " + user.displayRole(),
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

            if (loginView != null) {
                loginView.dispose();
            }

            routeByRole(user);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(loginView,
                    "Terjadi kesalahan: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void routeByRole(User user) {
        if (user instanceof Admin admin) {
            AdminController adminController = new AdminController(admin);
            AdminDashboardView dashboard = new AdminDashboardView(adminController);
            adminController.setView(dashboard);
            dashboard.setVisible(true);
        } else if (user instanceof Member member) {
            MemberController memberController = new MemberController(member);
            MemberDashboardView dashboard = new MemberDashboardView(memberController);
            memberController.setView(dashboard);
            dashboard.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null,
                    "Peran pengguna tidak dikenali.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
