package model;

import model.storage.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserExtractor implements ResultSetExtractor<User> {

    @Override
    public User extractData(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUser(rs.getString("username"));
        user.setPass(rs.getString("pass"));
        user.setEmail(rs.getString("email"));
        user.setRuolo(rs.getString("ruolo"));
        return user;
    }
}
