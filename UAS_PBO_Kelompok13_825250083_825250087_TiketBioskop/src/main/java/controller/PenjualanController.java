package main.java.controller;

import main.java.model.*;
import main.java.database.*;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.collections.FXCollections;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;
import javafx.stage.Modality;

public class PenjualanController {

    @FXML private ComboBox<Film> cbFilm;
    @FXML private ComboBox<JadwalTayang> cbJam;
    @FXML private ComboBox<String> cbKursi;
    @FXML private ComboBox<String> cbKursi2;

    @FXML private ComboBox<Bundling> cbBundling;
    @FXML private ComboBox<String> cbMinuman1;
    @FXML private ComboBox<String> cbMinuman2;
    @FXML private ComboBox<String> cbMakanan;

    @FXML private Label lblStudio;
    @FXML private Label lblHarga;
    @FXML private Label lblTotal;
    @FXML private Label lblPesan;
    @FXML private Label lblStrukTiket;

    @FXML private TextArea txtStrukBundling;

    @FXML private CheckBox chkBundling;

    @FXML private VBox boxBundling;
    @FXML private VBox boxKursi2;
    @FXML private VBox boxMinuman1;
    @FXML private VBox boxMinuman2;
    @FXML private VBox boxMakanan;
    @FXML private VBox boxStrukBundling;

    private Kasir kasir;

    private Film film;
    private JadwalTayang jadwal;
    private Bundling bundling;

    private FilmDAO filmDAO = new FilmDAO();
    private TiketDAO tiketDAO = new TiketDAO();
    private BundlingDAO bundlingDAO = new BundlingDAO();
    private PenjualanDAO penjualanDAO = new PenjualanDAO();

    private JadwalTayangDAO jadwalTayangDAO =
        new JadwalTayangDAO();

    private final String[] daftarKursi = {
        "A1", "A2", "A3", "A4",
        "B1", "B2", "B3", "B4",
        "C1", "C2", "C3", "C4"
    };

    public void setKasir(Kasir kasir) {
        this.kasir = kasir;
    }

    @FXML
    public void initialize() {

        aturTampilanBundling(false);

        boxStrukBundling.setVisible(false);
        boxStrukBundling.setManaged(false);

        cbMinuman1.setItems(
            FXCollections.observableArrayList(
                "Coca-Cola", "Sprite", "Fanta"
            )
        );

        cbMinuman2.setItems(
            FXCollections.observableArrayList(
                "Coca-Cola", "Sprite", "Fanta"
            )
        );

        cbMakanan.setItems(
            FXCollections.observableArrayList(
                "Hotdog", "French Fries"
            )
        );

        try {

            cbFilm.setItems(
                FXCollections.observableArrayList(
                    filmDAO.getAllFilm()
                )
            );

            cbBundling.setItems(
                FXCollections.observableArrayList(
                    bundlingDAO.getAllBundling()
                )
            );

        } catch (SQLException e) {

            lblPesan.setText(
                "Gagal mengambil data: " + e.getMessage()
            );
        }

        cbFilm.setOnAction(e -> pilihFilm());
        cbJam.setOnAction(e -> pilihJamTayang());
        cbKursi.setOnAction(e -> hitungTotal());
        cbKursi2.setOnAction(e -> hitungTotal());
        cbBundling.setOnAction(e -> pilihBundling());

        chkBundling.setOnAction(e -> {

            boolean dipilih = chkBundling.isSelected();

            aturTampilanBundling(dipilih);

            if (!dipilih) {

                cbBundling.getSelectionModel()
                    .clearSelection();

                bundling = null;

                cbKursi2.getSelectionModel()
                    .clearSelection();

                cbMinuman1.getSelectionModel()
                    .clearSelection();

                cbMinuman2.getSelectionModel()
                    .clearSelection();

                cbMakanan.getSelectionModel()
                    .clearSelection();

                aturPilihanBundling();
            }

            hitungTotal();
        });
    }

    private void aturTampilanBundling(boolean tampil) {

        boxBundling.setVisible(tampil);
        boxBundling.setManaged(tampil);
    }

    private void pilihFilm() {

        film = cbFilm.getValue();
        jadwal = null;

        cbJam.getItems().clear();
        cbKursi.getItems().clear();
        cbKursi2.getItems().clear();

        lblStudio.setText("-");
        lblHarga.setText("Rp0");

        if (film == null) {
            hitungTotal();
            return;
        }

        try {

            lblStudio.setText(film.getStudio());

            lblHarga.setText(
                "Rp" + (int) film.getHarga()
            );

            cbJam.setItems(
                FXCollections.observableArrayList(
                    jadwalTayangDAO.getJadwalByFilm(film)
                )
            );

            lblPesan.setText(
                "Silakan pilih jam tayang."
            );

            hitungTotal();

        } catch (SQLException e) {

            lblPesan.setText(
                "Gagal mengambil jadwal: " + e.getMessage()
            );
        }
    }

    private void pilihJamTayang() {

        jadwal = cbJam.getValue();

        cbKursi.getItems().clear();
        cbKursi2.getItems().clear();

        if (jadwal == null) {
            hitungTotal();
            return;
        }

        try {

            ArrayList<String> terjual =
                tiketDAO.getKursiTerjual(jadwal.getId());

            ArrayList<String> tersedia =
                new ArrayList<String>();

            for (String kursi : daftarKursi) {

                if (!terjual.contains(kursi)) {
                    tersedia.add(kursi);
                }
            }

            cbKursi.setItems(
                FXCollections.observableArrayList(tersedia)
            );

            cbKursi2.setItems(
                FXCollections.observableArrayList(tersedia)
            );

            lblPesan.setText("");

            hitungTotal();

        } catch (SQLException e) {

            lblPesan.setText(
                "Gagal mengambil kursi: " + e.getMessage()
            );
        }
    }

    private void pilihBundling() {

        bundling = cbBundling.getValue();

        cbKursi2.getSelectionModel().clearSelection();
        cbMinuman1.getSelectionModel().clearSelection();
        cbMinuman2.getSelectionModel().clearSelection();
        cbMakanan.getSelectionModel().clearSelection();

        aturPilihanBundling();
        hitungTotal();
    }

    private void aturPilihanBundling() {

        boxKursi2.setVisible(false);
        boxKursi2.setManaged(false);

        boxMinuman1.setVisible(false);
        boxMinuman1.setManaged(false);

        boxMinuman2.setVisible(false);
        boxMinuman2.setManaged(false);

        boxMakanan.setVisible(false);
        boxMakanan.setManaged(false);

        if (bundling == null) {
            return;
        }

        String nama = bundling.getNama();

        if (nama.equals("Paket Single")) {

            boxMinuman1.setVisible(true);
            boxMinuman1.setManaged(true);

        } else if (nama.equals("Paket Couple")) {

            boxKursi2.setVisible(true);
            boxKursi2.setManaged(true);

            boxMinuman1.setVisible(true);
            boxMinuman1.setManaged(true);

            boxMinuman2.setVisible(true);
            boxMinuman2.setManaged(true);

        } else if (nama.equals("Paket Makanan Berat")) {

            boxMakanan.setVisible(true);
            boxMakanan.setManaged(true);
        }
    }

    private void hitungTotal() {

        double total = 0;

        if (film != null &&
            jadwal != null &&
            cbKursi.getValue() != null) {

            if (chkBundling.isSelected()) {

                if (bundling != null) {
                    total = bundling.hitungHarga();
                }

            } else {

                total = film.getHarga();
            }
        }

        lblTotal.setText("Rp" + (int) total);
    }

    private boolean validasi() {

        if (film == null) {
            lblPesan.setText("Pilih film terlebih dahulu.");
            return false;
        }

        if (jadwal == null) {
            lblPesan.setText("Pilih jam tayang terlebih dahulu.");
            return false;
        }

        if (cbKursi.getValue() == null) {
            lblPesan.setText("Pilih kursi terlebih dahulu.");
            return false;
        }

        if (chkBundling.isSelected()) {

            if (bundling == null) {
                lblPesan.setText("Pilih paket bundling.");
                return false;
            }

            String nama = bundling.getNama();

            if (nama.equals("Paket Single")) {

                if (cbMinuman1.getValue() == null) {
                    lblPesan.setText("Pilih minuman.");
                    return false;
                }

            } else if (nama.equals("Paket Couple")) {

                if (cbKursi2.getValue() == null) {
                    lblPesan.setText("Pilih kursi kedua.");
                    return false;
                }

                if (cbKursi.getValue().equals(
                        cbKursi2.getValue())) {

                    lblPesan.setText(
                        "Kursi tidak boleh sama."
                    );

                    return false;
                }

                if (cbMinuman1.getValue() == null ||
                    cbMinuman2.getValue() == null) {

                    lblPesan.setText(
                        "Pilih kedua minuman."
                    );

                    return false;
                }

            } else if (nama.equals("Paket Makanan Berat")) {

                if (cbMakanan.getValue() == null) {
                    lblPesan.setText("Pilih makanan.");
                    return false;
                }
            }
        }

        return true;
    }

    @FXML
    private void handleSimpan() {

        if (kasir == null) {
            lblPesan.setText("Kasir belum login.");
            return;
        }

        if (!validasi()) {
            return;
        }

        try {

            String tanggalWaktu =
                LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern(
                        "dd-MM-yyyy HH:mm"
                    )
                );

            Penjualan penjualan = new Penjualan(
                0,
                tanggalWaktu,
                kasir
            );

            if (!chkBundling.isSelected()) {

                Tiket tiket = new Tiket(
                    0,
                    film,
                    jadwal,
                    cbKursi.getValue()
                );

                penjualan.addItem(tiket);

            } else {

                Bundling paket = new Bundling(
                    bundling.getId(),
                    bundling.getNama(),
                    bundling.getHarga()
                );

                Tiket tiket1 = new Tiket(
                    0,
                    film,
                    jadwal,
                    cbKursi.getValue()
                );

                paket.addItem(tiket1);

                String nama = bundling.getNama();

                if (nama.equals("Paket Single")) {

                    paket.addItem(
                        new Bundling(0, "Popcorn", 0)
                    );

                    paket.addItem(
                        new Bundling(
                            0,
                            "Medium " + cbMinuman1.getValue(),
                            0
                        )
                    );

                } else if (nama.equals("Paket Couple")) {

                    Tiket tiket2 = new Tiket(
                        0,
                        film,
                        jadwal,
                        cbKursi2.getValue()
                    );

                    paket.addItem(tiket2);

                    paket.addItem(
                        new Bundling(0, "Popcorn", 0)
                    );

                    paket.addItem(
                        new Bundling(
                            0,
                            "Medium " + cbMinuman1.getValue(),
                            0
                        )
                    );

                    paket.addItem(
                        new Bundling(
                            0,
                            "Medium " + cbMinuman2.getValue(),
                            0
                        )
                    );

                } else if (nama.equals("Paket Makanan Berat")) {

                    paket.addItem(
                        new Bundling(
                            0,
                            cbMakanan.getValue(),
                            0
                        )
                    );

                    paket.addItem(
                        new Bundling(
                            0,
                            "Medium Milo Dinosaurs",
                            0
                        )
                    );
                }

                penjualan.addItem(paket);
            }

            int idPenjualan =
                penjualanDAO.simpan(penjualan);

            Penjualan hasil = new Penjualan(
                idPenjualan,
                tanggalWaktu,
                kasir
            );

            for (Item item : penjualan.getListItem()) {
                hasil.addItem(item);
            }

            lblStrukTiket.setText(
                hasil.getStrukTiket()
            );

            boolean adaBundling =
                chkBundling.isSelected();

            boxStrukBundling.setVisible(adaBundling);
            boxStrukBundling.setManaged(adaBundling);

            if (adaBundling) {

                txtStrukBundling.setText(
                    hasil.getStrukBundling()
                );

            } else {

                txtStrukBundling.clear();
            }

            // Memuat ulang daftar kursi supaya kursi yang baru
            // terjual tidak bisa dipilih lagi
            pilihJamTayang();

            lblPesan.setText(
                "Penjualan berhasil disimpan!"
            );

        } catch (SQLException e) {

            lblPesan.setText(
                "Gagal menyimpan transaksi: " +
                e.getMessage()
            );

        } catch (Exception e) {

            lblPesan.setText(
                "Terjadi kesalahan: " +
                e.getMessage()
            );
        }
    }

    @FXML
    private void handleReset() {

        cbFilm.getSelectionModel().clearSelection();
        cbJam.getSelectionModel().clearSelection();

        cbJam.getItems().clear();
        cbKursi.getItems().clear();
        cbKursi2.getItems().clear();

        cbBundling.getSelectionModel().clearSelection();

        cbMinuman1.getSelectionModel().clearSelection();
        cbMinuman2.getSelectionModel().clearSelection();
        cbMakanan.getSelectionModel().clearSelection();

        chkBundling.setSelected(false);

        film = null;
        jadwal = null;
        bundling = null;

        lblStudio.setText("-");
        lblHarga.setText("Rp0");
        lblTotal.setText("Rp0");

        lblStrukTiket.setText("");
        txtStrukBundling.clear();
        lblPesan.setText("");

        aturTampilanBundling(false);
        aturPilihanBundling();

        boxStrukBundling.setVisible(false);
        boxStrukBundling.setManaged(false);
    }

    @FXML
    private void handleRiwayat() {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/main/resources/riwayat_penjualan.fxml"
                )
            );

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle(
                "BIOSKOP III - Riwayat Penjualan"
            );

            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            lblPesan.setText(
                "Gagal membuka riwayat: " +
                e.getMessage()
            );
        }
    }

    // LOGOUT DENGAN KONFIRMASI

    @FXML
    private void handleLogout() {

        Alert konfirmasi =
            new Alert(Alert.AlertType.CONFIRMATION);

        konfirmasi.setTitle("Logout");
        konfirmasi.setHeaderText("Logout dari Sistem");

        konfirmasi.setContentText(
            "Apakah kamu yakin ingin keluar dari sistem?"
        );

        konfirmasi.getButtonTypes().setAll(
            ButtonType.OK,
            ButtonType.CANCEL
        );

        konfirmasi.showAndWait().ifPresent(jawaban -> {

            if (jawaban == ButtonType.OK) {

                try {

                    FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                            "/main/resources/login_form.fxml"
                        )
                    );

                    Parent root = loader.load();

                    Stage stage = (Stage)
                        lblPesan.getScene().getWindow();

                    stage.setMaximized(false);

                    stage.setScene(new Scene(root));

                    stage.setTitle(
                        "BIOSKOP III - Login"
                    );

                    stage.setWidth(450);
                    stage.setHeight(430);

                    stage.centerOnScreen();
                    stage.show();

                } catch (Exception e) {

                    e.printStackTrace();

                    lblPesan.setText(
                        "Gagal logout: " + e.getMessage()
                    );
                }
            }
            
        });
    }
        private void muatDaftarFilm() {

        try {

            cbFilm.setItems(
                FXCollections.observableArrayList(
                    filmDAO.getAllFilm()
                )
            );

            cbFilm.getSelectionModel().clearSelection();

            film = null;
            jadwal = null;

            cbJam.getItems().clear();
            cbKursi.getItems().clear();
            cbKursi2.getItems().clear();

            lblStudio.setText("-");
            lblHarga.setText("Rp0");

            hitungTotal();

        } catch (SQLException e) {

            lblPesan.setText(
                "Gagal memperbarui daftar film: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleKelolaFilm() {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/main/resources/kelola_film.fxml"
                )
            );

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("BIOSKOP III - Kelola Film");

            stage.initOwner(
                (Stage) lblPesan.getScene().getWindow()
            );

            stage.initModality(Modality.WINDOW_MODAL);

            stage.setScene(new Scene(root));
            stage.setMaximized(true);

            stage.showAndWait();

            // Memuat ulang film setelah halaman Kelola Film ditutup
            muatDaftarFilm();

        } catch (Exception e) {

            e.printStackTrace();

            lblPesan.setText(
                "Gagal membuka Kelola Film: " + e.getMessage()
            );
        }
    }
}