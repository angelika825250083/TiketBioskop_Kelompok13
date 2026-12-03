package main.java.database;

import main.java.model.Film;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FilmDAO {

    public ArrayList<Film> getAllFilm() throws SQLException {

        ArrayList<Film> daftarFilm = new ArrayList<>();

        String sql =
            "SELECT id, judul_film, studio, harga " +
            "FROM film WHERE aktif = TRUE ORDER BY id";

        try (
            Connection conn = PostgreSQLConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Film film = new Film(
                    rs.getInt("id"),
                    rs.getString("judul_film"),
                    rs.getString("studio"),
                    rs.getDouble("harga")
                );

                daftarFilm.add(film);
            }
        }

        return daftarFilm;
    }

    public void tambahFilm(
            String judulFilm,
            String studio,
            double harga
    ) throws SQLException {

        String sql =
            "INSERT INTO film (judul_film, studio, harga) " +
            "VALUES (?, ?, ?)";

        try (
            Connection conn = PostgreSQLConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, judulFilm);
            ps.setString(2, studio);
            ps.setDouble(3, harga);

            ps.executeUpdate();
        }
    }

    public void updateFilm(
            int id,
            String judulFilm,
            String studio,
            double harga
    ) throws SQLException {

        String sql =
            "UPDATE film SET judul_film = ?, " +
            "studio = ?, harga = ? " +
            "WHERE id = ? AND aktif = TRUE";

        try (
            Connection conn = PostgreSQLConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, judulFilm);
            ps.setString(2, studio);
            ps.setDouble(3, harga);
            ps.setInt(4, id);

            int hasil = ps.executeUpdate();

            if (hasil == 0) {
                throw new SQLException("Film tidak ditemukan.");
            }
        }
    }

    // Soft delete: film tidak benar-benar dihapus dari database,
    // hanya ditandai aktif = FALSE. Dengan begitu film hilang dari
    // daftar penayangan, tetapi riwayat penjualan yang sudah ada
    // tetap bisa menampilkan judul film tersebut.
    public void hapusFilm(int id) throws SQLException {

        String sql =
            "UPDATE film SET aktif = FALSE " +
            "WHERE id = ? AND aktif = TRUE";

        try (
            Connection conn = PostgreSQLConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            int hasil = ps.executeUpdate();

            if (hasil == 0) {
                throw new SQLException(
                    "Film tidak ditemukan atau sudah dihapus."
                );
            }
        }
    }
}