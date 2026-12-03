package main.java.database;

import main.java.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Types;

public class PenjualanDAO {

    public int simpan(Penjualan penjualan)
            throws SQLException {

        Connection conn =
            PostgreSQLConnection.getConnection();

        try {

            conn.setAutoCommit(false);

            String sqlPenjualan =
                "INSERT INTO penjualan " +
                "(tanggal_waktu, kasir_id, total) " +
                "VALUES (to_timestamp(?, 'DD-MM-YYYY HH24:MI'), ?, ?)";

            int saleID;

            try (
                PreparedStatement ps =
                    conn.prepareStatement(
                        sqlPenjualan,
                        Statement.RETURN_GENERATED_KEYS
                    )
            ) {

                ps.setString(
                    1,
                    penjualan.getTanggalWaktu()
                );

                ps.setInt(
                    2,
                    penjualan.getKasir().getId()
                );

                ps.setDouble(
                    3,
                    penjualan.hitungTotal()
                );

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (!rs.next()) {
                        throw new SQLException(
                            "ID penjualan gagal dibuat."
                        );
                    }

                    saleID = rs.getInt(1);
                }
            }

            for (Item item : penjualan.getListItem()) {

                if (item instanceof Tiket) {

                    simpanTiket(
                        conn,
                        saleID,
                        (Tiket) item,
                        null
                    );

                } else if (item instanceof Bundling) {

                    Bundling paket = (Bundling) item;

                    for (Item isi : paket.getDaftarItem()) {

                        if (isi instanceof Tiket) {

                            simpanTiket(
                                conn,
                                saleID,
                                (Tiket) isi,
                                paket.getId()
                            );

                        } else {

                            String sqlDetail =
                                "INSERT INTO detail_bundling " +
                                "(penjualan_id, bundling_id, nama_item) " +
                                "VALUES (?, ?, ?)";

                            try (
                                PreparedStatement detail =
                                    conn.prepareStatement(sqlDetail)
                            ) {

                                detail.setInt(1, saleID);
                                detail.setInt(2, paket.getId());
                                detail.setString(3, isi.getNama());

                                detail.executeUpdate();
                            }
                        }
                    }
                }
            }

            conn.commit();

            return saleID;

        } catch (SQLException e) {

            conn.rollback();
            throw e;

        } finally {

            try {
                conn.setAutoCommit(true);
            } finally {
                conn.close();
            }
        }
    }

    // Mengecek ulang di dalam transaksi apakah kursi sudah terjual
    // untuk jadwal yang sama pada hari ini. Ini mencegah kursi yang
    // sama terjual dua kali (misalnya kasir menekan simpan dua kali).
    private void cekKursiTersedia(
            Connection conn,
            Tiket tiket
    ) throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM tiket t " +
            "JOIN penjualan p ON t.penjualan_id = p.id " +
            "WHERE t.jadwal_id = ? AND t.no_kursi = ? " +
            "AND p.tanggal_waktu::date = CURRENT_DATE";

        try (
            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setInt(1, tiket.getJadwal().getId());
            ps.setString(2, tiket.getNoKursi());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException(
                        "Kursi " + tiket.getNoKursi() +
                        " sudah terjual untuk jadwal ini."
                    );
                }
            }
        }
    }

    private void simpanTiket(
            Connection conn,
            int saleID,
            Tiket tiket,
            Integer bundlingID
    ) throws SQLException {

        cekKursiTersedia(conn, tiket);

        String sql =
            "INSERT INTO tiket " +
            "(penjualan_id, film_id, jadwal_id, no_kursi, " +
            "bundling_id, harga) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (
            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setInt(1, saleID);
            ps.setInt(2, tiket.getFilm().getId());
            ps.setInt(3, tiket.getJadwal().getId());
            ps.setString(4, tiket.getNoKursi());

            if (bundlingID == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, bundlingID);
            }

            ps.setDouble(6, tiket.getHarga());

            ps.executeUpdate();
        }
    }
}