package main.java.database;

import main.java.model.Film;
import main.java.model.JadwalTayang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;

import java.time.LocalTime;
import java.util.ArrayList;

public class JadwalTayangDAO {

    // Mengambil seluruh jadwal berdasarkan film yang dipilih
    public ArrayList<JadwalTayang> getJadwalByFilm(
            Film film
    ) throws SQLException {

        ArrayList<JadwalTayang> daftarJadwal =
            new ArrayList<>();

        String sql =
            "SELECT id, jam_tayang " +
            "FROM jadwal_tayang " +
            "WHERE film_id = ? " +
            "ORDER BY jam_tayang";

        try (
            Connection conn = PostgreSQLConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, film.getId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    JadwalTayang jadwal =
                        new JadwalTayang(
                            rs.getInt("id"),
                            film,
                            rs.getTime("jam_tayang").toLocalTime()
                        );

                    daftarJadwal.add(jadwal);
                }
            }
        }

        return daftarJadwal;
    }

    // Menambahkan jadwal tayang
    public void tambahJadwal(
            int filmId,
            LocalTime jamTayang
    ) throws SQLException {

        String sql =
            "INSERT INTO jadwal_tayang (film_id, jam_tayang) " +
            "VALUES (?, ?)";

        try (
            Connection conn = PostgreSQLConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, filmId);
            ps.setTime(2, Time.valueOf(jamTayang));

            ps.executeUpdate();
        }
    }

    // Mengecek apakah jadwal sudah memiliki tiket terjual
    private boolean jadwalMemilikiTiket(
            Connection conn,
            int jadwalId
    ) throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM tiket WHERE jadwal_id = ?";

        try (
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, jadwalId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Mengedit jam tayang
    public void updateJadwal(
            int jadwalId,
            LocalTime jamTayang
    ) throws SQLException {

        try (
            Connection conn = PostgreSQLConnection.getConnection()
        ) {

            if (jadwalMemilikiTiket(conn, jadwalId)) {

                throw new SQLException(
                    "Jam tayang tidak dapat diubah karena " +
                    "sudah memiliki tiket terjual."
                );
            }

            String sql =
                "UPDATE jadwal_tayang " +
                "SET jam_tayang = ? " +
                "WHERE id = ?";

            try (
                PreparedStatement ps = conn.prepareStatement(sql)
            ) {

                ps.setTime(1, Time.valueOf(jamTayang));
                ps.setInt(2, jadwalId);

                int hasil = ps.executeUpdate();

                if (hasil == 0) {

                    throw new SQLException(
                        "Jadwal tayang tidak ditemukan."
                    );
                }
            }
        }
    }

    // Menghapus jadwal tayang
    public void hapusJadwal(
            int jadwalId
    ) throws SQLException {

        try (
            Connection conn = PostgreSQLConnection.getConnection()
        ) {

            if (jadwalMemilikiTiket(conn, jadwalId)) {

                throw new SQLException(
                    "Jadwal tidak dapat dihapus karena " +
                    "sudah memiliki tiket terjual."
                );
            }

            String sql =
                "DELETE FROM jadwal_tayang WHERE id = ?";

            try (
                PreparedStatement ps = conn.prepareStatement(sql)
            ) {

                ps.setInt(1, jadwalId);

                int hasil = ps.executeUpdate();

                if (hasil == 0) {

                    throw new SQLException(
                        "Jadwal tayang tidak ditemukan."
                    );
                }
            }
        }
    }
}