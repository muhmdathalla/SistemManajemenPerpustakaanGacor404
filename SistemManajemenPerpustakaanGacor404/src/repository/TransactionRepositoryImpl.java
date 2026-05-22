package repository;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;

public class TransactionRepositoryImpl implements TransactionRepository {

    @Override
    public List<Transaction> findAll() {
        return queryTransactions(
                "SELECT t.transaction_id, t.member_id, t.book_id, t.borrow_date, t.return_date, "
                        + "t.status, t.fine, u.full_name AS member_name, b.title AS book_title "
                        + "FROM transactions t "
                        + "INNER JOIN users u ON t.member_id = u.id "
                        + "INNER JOIN books b ON t.book_id = b.id "
                        + "ORDER BY t.transaction_id DESC"
        );
    }

    @Override
    public List<Transaction> findByMemberId(int memberId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.member_id, t.book_id, t.borrow_date, t.return_date, "
                + "t.status, t.fine, u.full_name AS member_name, b.title AS book_title "
                + "FROM transactions t "
                + "INNER JOIN users u ON t.member_id = u.id "
                + "INNER JOIN books b ON t.book_id = b.id "
                + "WHERE t.member_id = ? ORDER BY t.transaction_id DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("TransactionRepositoryImpl.findByMemberId: " + ex.getMessage());
        }
        return list;
    }

    @Override
    public boolean borrowBook(int memberId, int bookId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);

            String stockSql = "UPDATE books SET stock = stock - 1, "
                    + "status = IF(stock - 1 <= 0, 'UNAVAILABLE', status) "
                    + "WHERE id = ? AND stock > 0";
            try (PreparedStatement psStock = conn.prepareStatement(stockSql)) {
                psStock.setInt(1, bookId);
                if (psStock.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            String sql = "INSERT INTO transactions (member_id, book_id, borrow_date, status) "
                    + "VALUES (?, ?, ?, 'BORROWED')";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, memberId);
                ps.setInt(2, bookId);
                ps.setDate(3, Date.valueOf(LocalDate.now()));
                if (ps.executeUpdate() == 0) {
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
            System.err.println("TransactionRepositoryImpl.borrowBook: " + ex.getMessage());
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
    public boolean returnBook(int transactionId, double fine) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            if (conn == null) {
                return false;
            }

            Transaction transaction = findById(transactionId);
            if (transaction == null || "RETURNED".equalsIgnoreCase(transaction.getStatus())) {
                return false;
            }

            conn.setAutoCommit(false);

            String sql = "UPDATE transactions SET return_date=?, status='RETURNED', fine=? "
                    + "WHERE transaction_id=? AND status='BORROWED'";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setDouble(2, fine);
                ps.setInt(3, transactionId);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            String stockSql = "UPDATE books SET stock = stock + 1, status = 'AVAILABLE' WHERE id = ?";
            try (PreparedStatement psStock = conn.prepareStatement(stockSql)) {
                psStock.setInt(1, transaction.getBookId());
                if (psStock.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            String fineSql = "UPDATE members SET fine_amount = fine_amount + ? WHERE user_id = ?";
            try (PreparedStatement psFine = conn.prepareStatement(fineSql)) {
                psFine.setDouble(1, fine);
                psFine.setInt(2, transaction.getMemberId());
                psFine.executeUpdate();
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
            System.err.println("TransactionRepositoryImpl.returnBook: " + ex.getMessage());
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
    public Transaction findById(int transactionId) {
        String sql = "SELECT t.transaction_id, t.member_id, t.book_id, t.borrow_date, t.return_date, "
                + "t.status, t.fine, u.full_name AS member_name, b.title AS book_title "
                + "FROM transactions t "
                + "INNER JOIN users u ON t.member_id = u.id "
                + "INNER JOIN books b ON t.book_id = b.id "
                + "WHERE t.transaction_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("TransactionRepositoryImpl.findById: " + ex.getMessage());
        }
        return null;
    }

    private List<Transaction> queryTransactions(String sql) {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println("TransactionRepositoryImpl.query: " + ex.getMessage());
        }
        return list;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction(
                rs.getInt("transaction_id"),
                rs.getInt("member_id"),
                rs.getInt("book_id"),
                rs.getDate("borrow_date").toLocalDate(),
                rs.getDate("return_date") != null ? rs.getDate("return_date").toLocalDate() : null,
                rs.getString("status"),
                rs.getDouble("fine")
        );
        t.setMemberName(rs.getString("member_name"));
        t.setBookTitle(rs.getString("book_title"));
        return t;
    }
}
