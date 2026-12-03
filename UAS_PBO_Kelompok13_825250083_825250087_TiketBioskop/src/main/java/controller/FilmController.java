package main.java.controller;

import main.java.model.Film;
import main.java.model.JadwalTayang;
import main.java.database.FilmDAO;
import main.java.database.JadwalTayangDAO;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableCell;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.Stage;

public class FilmController {

    // TABEL FILM
    @FXML private TableView<Film> tabelFilm;

    @FXML private TableColumn<Film, Integer> colID;
    @FXML private TableColumn<Film, String> colJudul;
    @FXML private TableColumn<Film, String> colStudio;
    @FXML private TableColumn<Film, Double> colHarga;

    // FORM FILM
    @FXML private TextField txtJudul;
    @FXML private TextField txtStudio;
    @FXML private TextField txtHarga;

    // TABEL JADWAL
    @FXML private TableView<JadwalTayang> tabelJadwal;

    @FXML private TableColumn<JadwalTayang, Integer> colJadwalID;
    @FXML private TableColumn<JadwalTayang, LocalTime> colJamTayang;

    // FORM JADWAL
    @FXML private TextField txtJamTayang;

    // LABEL PESAN
    @FXML private Label lblPesan;
    @FXML private Label lblFilmTerpilih;

    private final FilmDAO filmDAO = new FilmDAO();
    private final JadwalTayangDAO jadwalDAO = new JadwalTayangDAO();

    private Film filmTerpilih;
    private JadwalTayang jadwalTerpilih;

    private final DateTimeFormatter formatJam =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {

        // Mengatur kolom tabel film
        colID.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        colJudul.setCellValueFactory(
            new PropertyValueFactory<>("judulFilm")
        );

        colStudio.setCellValueFactory(
            new PropertyValueFactory<>("studio")
        );

        colHarga.setCellValueFactory(
            new PropertyValueFactory<>("harga")
        );

        // Format harga menjadi Rupiah
        colHarga.setCellFactory(column ->
            new TableCell<Film, Double>() {

                @Override
                protected void updateItem(Double harga, boolean empty) {

                    super.updateItem(harga, empty);

                    if (empty || harga == null) {
                        setText(null);
                    } else {

                        NumberFormat format =
                            NumberFormat.getCurrencyInstance(
                                new Locale("id", "ID")
                            );

                        setText(format.format(harga));
                    }
                }
            }
        );

        // Mengatur kolom tabel jadwal
        colJadwalID.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        colJamTayang.setCellValueFactory(
            new PropertyValueFactory<>("jamTayang")
        );

        colJamTayang.setCellFactory(column ->
            new TableCell<JadwalTayang, LocalTime>() {

                @Override
                protected void updateItem(LocalTime jam, boolean empty) {

                    super.updateItem(jam, empty);

                    if (empty || jam == null) {
                        setText(null);
                    } else {
                        setText(jam.format(formatJam));
                    }
                }
            }
        );

        // Ketika film dipilih dari tabel
        tabelFilm.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, baru) -> {

                filmTerpilih = baru;

                jadwalTerpilih = null;
                tabelJadwal.getItems().clear();
                txtJamTayang.clear();

                if (baru != null) {

                    txtJudul.setText(baru.getJudulFilm());
                    txtStudio.setText(baru.getStudio());
                    txtHarga.setText(
                        String.valueOf(baru.getHarga())
                    );

                    lblFilmTerpilih.setText(
                        "Jadwal tayang untuk: " + baru.getJudulFilm()
                    );

                    tampilkanJadwal();

                } else {

                    lblFilmTerpilih.setText(
                        "Pilih film terlebih dahulu untuk mengelola jadwal."
                    );
                }
            });

        // Ketika jadwal dipilih dari tabel
        tabelJadwal.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, baru) -> {

                jadwalTerpilih = baru;

                if (baru != null) {

                    txtJamTayang.setText(
                        baru.getJamTayang().format(formatJam)
                    );
                }
            });

        tampilkanFilm();
    }

    // =========================
    // BAGIAN DATA FILM
    // =========================

    private void tampilkanFilm() {

        try {

            ArrayList<Film> daftarFilm =
                filmDAO.getAllFilm();

            tabelFilm.setItems(
                FXCollections.observableArrayList(daftarFilm)
            );

        } catch (SQLException e) {

            tampilkanPesan(
                "Gagal mengambil data film: " + e.getMessage()
            );
        }
    }

    private boolean validasiFilm() {

        if (txtJudul.getText().trim().isEmpty()) {

            tampilkanPesan("Judul film harus diisi.");
            return false;
        }

        if (txtStudio.getText().trim().isEmpty()) {

            tampilkanPesan("Studio harus diisi.");
            return false;
        }

        if (txtHarga.getText().trim().isEmpty()) {

            tampilkanPesan("Harga film harus diisi.");
            return false;
        }

        try {

            double harga = Double.parseDouble(
                txtHarga.getText().trim()
            );

            if (harga <= 0) {

                tampilkanPesan(
                    "Harga harus lebih besar dari 0."
                );

                return false;
            }

        } catch (NumberFormatException e) {

            tampilkanPesan(
                "Harga harus berupa angka."
            );

            return false;
        }

        return true;
    }

    @FXML
    private void handleTambah() {

        if (!validasiFilm()) {
            return;
        }

        try {

            filmDAO.tambahFilm(
                txtJudul.getText().trim(),
                txtStudio.getText().trim(),
                Double.parseDouble(txtHarga.getText().trim())
            );

            tampilkanPesan("Film berhasil ditambahkan.");

            tampilkanFilm();
            handleReset();

        } catch (SQLException e) {

            tampilkanPesan(
                "Gagal menambahkan film: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleEdit() {

        if (filmTerpilih == null) {

            tampilkanPesan(
                "Pilih film yang ingin diedit dari tabel."
            );

            return;
        }

        if (!validasiFilm()) {
            return;
        }

        try {

            filmDAO.updateFilm(
                filmTerpilih.getId(),
                txtJudul.getText().trim(),
                txtStudio.getText().trim(),
                Double.parseDouble(txtHarga.getText().trim())
            );

            tampilkanPesan(
                "Data film berhasil diperbarui."
            );

            tampilkanFilm();
            handleReset();

        } catch (SQLException e) {

            tampilkanPesan(
                "Gagal mengedit film: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleHapus() {

        if (filmTerpilih == null) {

            tampilkanPesan(
                "Pilih film yang ingin dihapus dari tabel."
            );

            return;
        }

        Alert konfirmasi =
            new Alert(Alert.AlertType.CONFIRMATION);

        konfirmasi.setTitle("Hapus Film");
        konfirmasi.setHeaderText("Konfirmasi Hapus Film");

        konfirmasi.setContentText(
            "Apakah kamu yakin ingin menghapus film "
            + filmTerpilih.getJudulFilm() + "?\n\n"
            + "Film tidak akan tampil lagi di penayangan, "
            + "tetapi riwayat penjualannya tetap tersimpan."
        );

        konfirmasi.getButtonTypes().setAll(
            ButtonType.OK,
            ButtonType.CANCEL
        );

        konfirmasi.showAndWait().ifPresent(jawaban -> {

            if (jawaban == ButtonType.OK) {

                try {

                    filmDAO.hapusFilm(filmTerpilih.getId());

                    tampilkanPesan("Film berhasil dihapus.");

                    tampilkanFilm();
                    handleReset();

                } catch (SQLException e) {

                    tampilkanPesan(e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleReset() {

        txtJudul.clear();
        txtStudio.clear();
        txtHarga.clear();

        tabelFilm.getSelectionModel().clearSelection();

        filmTerpilih = null;
        jadwalTerpilih = null;

        tabelJadwal.getItems().clear();
        txtJamTayang.clear();

        lblFilmTerpilih.setText(
            "Pilih film terlebih dahulu untuk mengelola jadwal."
        );
    }

    // =========================
    // BAGIAN JADWAL TAYANG
    // =========================

    private void tampilkanJadwal() {

        if (filmTerpilih == null) {
            tabelJadwal.getItems().clear();
            return;
        }

        try {

            ArrayList<JadwalTayang> daftarJadwal =
                jadwalDAO.getJadwalByFilm(filmTerpilih);

            tabelJadwal.setItems(
                FXCollections.observableArrayList(daftarJadwal)
            );

        } catch (SQLException e) {

            tampilkanPesan(
                "Gagal mengambil jadwal tayang: " + e.getMessage()
            );
        }
    }

    private LocalTime ambilJamTayang() {

        String input = txtJamTayang.getText().trim();

        if (input.isEmpty()) {

            throw new IllegalArgumentException(
                "Jam tayang harus diisi."
            );
        }

        try {

            return LocalTime.parse(input, formatJam);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                "Format jam harus HH:mm, contoh 10:30 atau 19:00."
            );
        }
    }

    private boolean validasiFilmTerpilih() {

        if (filmTerpilih == null) {

            tampilkanPesan(
                "Pilih film dari tabel terlebih dahulu."
            );

            return false;
        }

        return true;
    }

    @FXML
    private void handleTambahJadwal() {

        if (!validasiFilmTerpilih()) {
            return;
        }

        try {

            LocalTime jam = ambilJamTayang();

            jadwalDAO.tambahJadwal(
                filmTerpilih.getId(),
                jam
            );

            tampilkanPesan(
                "Jadwal tayang berhasil ditambahkan."
            );

            tampilkanJadwal();
            resetFormJadwal();

        } catch (IllegalArgumentException e) {

            tampilkanPesan(e.getMessage());

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {

                tampilkanPesan(
                    "Jam tayang tersebut sudah terdaftar untuk film ini."
                );

            } else {

                tampilkanPesan(
                    "Gagal menambahkan jadwal: " + e.getMessage()
                );
            }
        }
    }

    @FXML
    private void handleEditJadwal() {

        if (!validasiFilmTerpilih()) {
            return;
        }

        if (jadwalTerpilih == null) {

            tampilkanPesan(
                "Pilih jadwal yang ingin diedit dari tabel."
            );

            return;
        }

        try {

            LocalTime jam = ambilJamTayang();

            jadwalDAO.updateJadwal(
                jadwalTerpilih.getId(),
                jam
            );

            tampilkanPesan(
                "Jam tayang berhasil diperbarui."
            );

            tampilkanJadwal();
            resetFormJadwal();

        } catch (IllegalArgumentException e) {

            tampilkanPesan(e.getMessage());

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {

                tampilkanPesan(
                    "Jam tayang tersebut sudah terdaftar untuk film ini."
                );

            } else {

                tampilkanPesan(
                    "Gagal mengedit jadwal: " + e.getMessage()
                );
            }
        }
    }

    @FXML
    private void handleHapusJadwal() {

        if (jadwalTerpilih == null) {

            tampilkanPesan(
                "Pilih jadwal yang ingin dihapus dari tabel."
            );

            return;
        }

        Alert konfirmasi =
            new Alert(Alert.AlertType.CONFIRMATION);

        konfirmasi.setTitle("Hapus Jadwal");
        konfirmasi.setHeaderText("Konfirmasi Hapus Jadwal");

        konfirmasi.setContentText(
            "Apakah kamu yakin ingin menghapus jadwal "
            + jadwalTerpilih.getJamTayang().format(formatJam)
            + " untuk film " + filmTerpilih.getJudulFilm() + "?"
        );

        konfirmasi.getButtonTypes().setAll(
            ButtonType.OK,
            ButtonType.CANCEL
        );

        konfirmasi.showAndWait().ifPresent(jawaban -> {

            if (jawaban == ButtonType.OK) {

                try {

                    jadwalDAO.hapusJadwal(
                        jadwalTerpilih.getId()
                    );

                    tampilkanPesan(
                        "Jadwal tayang berhasil dihapus."
                    );

                    tampilkanJadwal();
                    resetFormJadwal();

                } catch (SQLException e) {

                    tampilkanPesan(e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleResetJadwal() {
        resetFormJadwal();
    }

    private void resetFormJadwal() {

        txtJamTayang.clear();

        tabelJadwal.getSelectionModel().clearSelection();

        jadwalTerpilih = null;
    }

    // =========================
    // BAGIAN UMUM
    // =========================

    private void tampilkanPesan(String pesan) {
        lblPesan.setText(pesan);
    }

    @FXML
    private void handleKembali() {

        Stage stage = (Stage)
            tabelFilm.getScene().getWindow();

        stage.close();
    }
}