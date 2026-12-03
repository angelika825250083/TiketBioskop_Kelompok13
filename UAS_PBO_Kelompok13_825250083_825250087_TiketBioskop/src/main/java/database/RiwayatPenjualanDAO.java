package main.java.database;

import main.java.model.RiwayatPenjualan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;

public class RiwayatPenjualanDAO {

    public ArrayList<RiwayatPenjualan> getAllRiwayat()
            throws SQLException {

        ArrayList<RiwayatPenjualan> daftar =
            new ArrayList<RiwayatPenjualan>();

        String sql =
            "SELECT p.id, " +
            "to_char(p.tanggal_waktu, 'DD-MM-YYYY HH24:MI') AS tanggal_waktu, " +
            "k.username, p.total, " +

            "COALESCE((" +
            " SELECT string_agg(x.detail_tiket, ', ') " +
            " FROM (" +
            "   SELECT DISTINCT " +
            "       f.judul_film || " +
            "       CASE " +
            "           WHEN b.nama IS NOT NULL " +
            "           THEN ' + ' || b.nama " +
            "           ELSE '' " +
            "       END AS detail_tiket " +
            "   FROM tiket t " +
            "   JOIN film f ON t.film_id = f.id " +
            "   LEFT JOIN bundling b ON t.bundling_id = b.id " +
            "   WHERE t.penjualan_id = p.id " +
            " ) x" +
            "), 'Tidak ada tiket') AS detail_tiket, " +

            "COALESCE((" +
            " SELECT string_agg(DISTINCT db.nama_item, ', ') " +
            " FROM detail_bundling db " +
            " WHERE db.penjualan_id = p.id" +
            "), '') AS detail_item " +

            "FROM penjualan p " +
            "JOIN kasir k ON p.kasir_id = k.id " +
            "ORDER BY p.tanggal_waktu DESC, p.id DESC";

        try (
            Connection conn =
                PostgreSQLConnection.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                String detail =
                    rs.getString("detail_tiket");

                String detailItem =
                    rs.getString("detail_item");

                if (detailItem != null &&
                    !detailItem.isEmpty()) {

                    detail += " (" + detailItem + ")";
                }

                RiwayatPenjualan data =
                    new RiwayatPenjualan(
                        rs.getInt("id"),
                        rs.getString("tanggal_waktu"),
                        rs.getString("username"),
                        detail,
                        rs.getDouble("total")
                    );

                daftar.add(data);
            }
        }

        return daftar;
    }
}