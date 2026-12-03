package main.java.controller;

import main.java.model.RiwayatPenjualan;
import main.java.database.RiwayatPenjualanDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.text.NumberFormat;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableCell;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.Stage;

public class RiwayatPenjualanController {

    @FXML
    private TableView<RiwayatPenjualan> tabelRiwayat;

    @FXML
    private TableColumn<RiwayatPenjualan, Integer> colID;

    @FXML
    private TableColumn<RiwayatPenjualan, String> colTanggal;

    @FXML
    private TableColumn<RiwayatPenjualan, String> colKasir;

    @FXML
    private TableColumn<RiwayatPenjualan, String> colDetail;

    @FXML
    private TableColumn<RiwayatPenjualan, Double> colTotal;

    @FXML
    private Label lblJumlahTransaksi;

    @FXML
    private Label lblTotalPendapatan;

    @FXML
    private Label lblPesan;

    private RiwayatPenjualanDAO riwayatDAO =
        new RiwayatPenjualanDAO();

    @FXML
    public void initialize() {

        colID.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        colTanggal.setCellValueFactory(
            new PropertyValueFactory<>("tanggalWaktu")
        );

        colKasir.setCellValueFactory(
            new PropertyValueFactory<>("namaKasir")
        );

        colDetail.setCellValueFactory(
            new PropertyValueFactory<>("detail")
        );

        colTotal.setCellValueFactory(
            new PropertyValueFactory<>("total")
        );

        colTotal.setCellFactory(column ->
            new TableCell<RiwayatPenjualan, Double>() {

                @Override
                protected void updateItem(
                        Double harga,
                        boolean empty) {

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

        tampilkanRiwayat();
    }

    private void tampilkanRiwayat() {

        try {

            ArrayList<RiwayatPenjualan> daftar =
                riwayatDAO.getAllRiwayat();

            tabelRiwayat.setItems(
                FXCollections.observableArrayList(daftar)
            );

            double totalPendapatan = 0;

            for (RiwayatPenjualan data : daftar) {
                totalPendapatan += data.getTotal();
            }

            lblJumlahTransaksi.setText(
                String.valueOf(daftar.size())
            );

            NumberFormat format =
                NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
                );

            lblTotalPendapatan.setText(
                format.format(totalPendapatan)
            );

            lblPesan.setText("");

        } catch (SQLException e) {

            lblPesan.setText(
                "Gagal mengambil riwayat: " +
                e.getMessage()
            );
        }
    }

    @FXML
    private void handleRefresh() {
        tampilkanRiwayat();
    }

    @FXML
    private void handleKembali() {

        Stage stage = (Stage)
            tabelRiwayat.getScene().getWindow();

        stage.close();
    }
}