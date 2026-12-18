package model;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private DataSource dataSource;

    public UserDAO() {
    }

    public UserDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        }
        return connectDB.getConnection();
    }

    public int doCheckUser(User usr) {
        try (Connection con = getConnection()) {
            PreparedStatement statement = con.prepareStatement("select * from Utente where username=? and pass=?");
            statement.setString(1, usr.getUser());
            statement.setString(2, usr.getPass());

            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return 1;
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void doSave(User u) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Utente (username, pass, ruolo, email) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, u.getUser());
            ps.setString(2, u.getPass());
            ps.setString(3, (u.getRuolo() != null && !u.getRuolo().trim().isEmpty()) ? u.getRuolo() : "user");
            ps.setString(4, (u.getEmail() != null && !u.getEmail().trim().isEmpty()) ? u.getEmail() : (u.getUser() + "@example.com"));

            if (ps.executeUpdate() != 1) {
                throw new RuntimeException("INSERT error.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<User> doRetrieveAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, pass, ruolo, email FROM Utente";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            UserExtractor extractor = new UserExtractor();
            while (rs.next()) {
                users.add(extractor.extractData(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return users;
    }

    public User doRetrieveById(int id) {
        String sql = "SELECT id, username, pass, ruolo, email FROM Utente WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserExtractor().extractData(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public User doRetrieveByUsername(String username) {
        String sql = "SELECT id, username, pass, ruolo, email FROM Utente WHERE username = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserExtractor().extractData(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public boolean doUpdate(User u) {
        String sql = "UPDATE Utente SET username = ?, pass = ?, ruolo = ?, email = ? WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUser());
            ps.setString(2, u.getPass());
            ps.setString(3, (u.getRuolo() != null && !u.getRuolo().trim().isEmpty()) ? u.getRuolo() : "user");
            ps.setString(4, u.getEmail());
            ps.setInt(5, u.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean doDelete(int id) {
        String sql = "DELETE FROM Utente WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
