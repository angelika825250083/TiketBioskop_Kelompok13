package main.java.database;

import main.java.model.Bundling;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;

public class BundlingDAO {

    public ArrayList<Bundling> getAllBundling()
            throws SQLException {

        ArrayList<Bundling> daftar =
            new ArrayList<Bundling>();

        String sql =
            "SELECT id, nama, harga " +
            "FROM bundling ORDER BY id";

        try (
            Connection conn =
                PostgreSQLConnection.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Bundling bundling = new Bundling(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getDouble("harga")
                );

                daftar.add(bundling);
            }
        }

        return daftar;
    }
}