package repository;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.Member;
import model.User;

public class UserRepositoryImpl implements UserRepository {

    @Override
    public User authenticate(String username, String password) {
        String sql = "SELECT u.id, u.username, u.password, u.full_name, u.role, "
                + "m.member_id, m.fine_amount "
                + "FROM users u "
                + "LEFT JOIN members m ON u.id = m.user_id "
                + "WHERE u.username = ? AND u.password = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("UserRepositoryImpl.authenticate: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Member> findAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.password, u.full_name, m.member_id, m.fine_amount "
                + "FROM users u INNER JOIN members m ON u.id = m.user_id ORDER BY m.member_id";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add(mapMember(rs));
            }
        } catch (SQLException ex) {
            System.err.println("UserRepositoryImpl.findAllMembers: " + ex.getMessage());
        }
        return members;
    }

    @Override
    public Member findMemberByUserId(int userId) {
        String sql = "SELECT u.id, u.username, u.password, u.full_name, m.member_id, m.fine_amount "
                + "FROM users u INNER JOIN members m ON u.id = m.user_id WHERE u.id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMember(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("UserRepositoryImpl.findMemberByUserId: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public boolean insertMember(Member member, String rawPassword) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);

            String userSql = "INSERT INTO users (username, password, full_name, role) VALUES (?, ?, ?, 'MEMBER')";
            try (PreparedStatement psUser = conn.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, member.getUsername());
                psUser.setString(2, rawPassword);
                psUser.setString(3, member.getFullName());
                if (psUser.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                try (ResultSet keys = psUser.getGeneratedKeys()) {
                    if (keys.next()) {
                        member.setId(keys.getInt(1));
                    }
                }
            }

            String memberSql = "INSERT INTO members (user_id, member_id, fine_amount) VALUES (?, ?, ?)";
            try (PreparedStatement psMember = conn.prepareStatement(memberSql)) {
                psMember.setInt(1, member.getId());
                psMember.setString(2, member.getMemberId());
                psMember.setDouble(3, member.getFineAmount());
                if (psMember.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            System.err.println("UserRepositoryImpl.insertMember: " + ex.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public boolean updateMember(Member member, String rawPassword) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);

            String userSql = "UPDATE users SET username=?, password=?, full_name=? WHERE id=?";
            try (PreparedStatement psUser = conn.prepareStatement(userSql)) {
                psUser.setString(1, member.getUsername());
                psUser.setString(2, rawPassword);
                psUser.setString(3, member.getFullName());
                psUser.setInt(4, member.getId());
                psUser.executeUpdate();
            }

            String memberSql = "UPDATE members SET member_id=?, fine_amount=? WHERE user_id=?";
            try (PreparedStatement psMember = conn.prepareStatement(memberSql)) {
                psMember.setString(1, member.getMemberId());
                psMember.setDouble(2, member.getFineAmount());
                psMember.setInt(3, member.getId());
                psMember.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            System.err.println("UserRepositoryImpl.updateMember: " + ex.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public boolean deleteMember(int userId) {
        String sql = "DELETE FROM users WHERE id = ? AND role = 'MEMBER'";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("UserRepositoryImpl.deleteMember: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean usernameExists(String username, int excludeUserId) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? AND id <> ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setInt(2, excludeUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            System.err.println("UserRepositoryImpl.usernameExists: " + ex.getMessage());
        }
        return false;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        if ("ADMIN".equalsIgnoreCase(role)) {
            Admin admin = new Admin(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name")
            );
            return admin;
        }
        return mapMember(rs);
    }

    private Member mapMember(ResultSet rs) throws SQLException {
        Member member = new Member(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("full_name"),
                rs.getString("member_id"),
                rs.getDouble("fine_amount")
        );
        return member;
    }
}
