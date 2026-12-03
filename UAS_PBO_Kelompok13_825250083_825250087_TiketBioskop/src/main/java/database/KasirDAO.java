package main.java.database;

import main.java.model.Kasir;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

public class KasirDAO {

    public Kasir login(String username, String password)
            throws SQLException {

        String sql =
            "SELECT * FROM kasir WHERE username = ?";

        try (
            Connection conn =
                PostgreSQLConnection.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hash =
                        rs.getString("password");

                    if (BCrypt.checkpw(password, hash)) {

                        return new Kasir(
                            rs.getInt("id"),
                            rs.getString("username"),
                            hash
                        );
                    }
                }
            }
        }

        return null;
    }

    public void tambahKasir(
            String username,
            String password
    ) throws SQLException {

        String sql =
            "INSERT INTO kasir(username, password) " +
            "VALUES (?, ?)";

        String hash = BCrypt.hashpw(
            password,
            BCrypt.gensalt()
        );

        try (
            Connection conn =
                PostgreSQLConnection.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setString(1, username);
            ps.setString(2, hash);

            ps.executeUpdate();
        }
    }
}