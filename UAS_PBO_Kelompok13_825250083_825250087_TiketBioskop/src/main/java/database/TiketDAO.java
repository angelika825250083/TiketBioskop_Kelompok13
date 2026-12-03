package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class TiketDAO {

    public ArrayList<String> getKursiTerjual(
        int jadwalId
    ) throws SQLException {

        ArrayList<String> kursiTerjual = new ArrayList<>();

        // Jadwal tayang hanya menyimpan jam (tanpa tanggal),
        // jadi kursi dianggap terjual hanya untuk hari ini.
        // Besok kursi yang sama bisa dijual lagi.
        String sql =
            "SELECT t.no_kursi FROM tiket t " +
            "JOIN penjualan p ON t.penjualan_id = p.id " +
            "WHERE t.jadwal_id = ? " +
            "AND p.tanggal_waktu::date = CURRENT_DATE";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, jadwalId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    kursiTerjual.add(rs.getString("no_kursi"));
                }
            }
        }

        return kursiTerjual;
    }
}