package main.java.controller;

import main.java.database.KasirDAO;
import main.java.model.Kasir;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;

import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblPesan;

    @FXML
    private void handleLogin() {

        try {

            KasirDAO dao = new KasirDAO();

            Kasir kasir = dao.login(
                txtUsername.getText(),
                txtPassword.getText()
            );

            if (kasir == null) {

                lblPesan.setText(
                    "Username atau password salah."
                );

                return;
            }

            kasir.SignIn();

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/main/resources/penjualan.fxml"
                )
            );

            Parent root = loader.load();

            PenjualanController controller =
                loader.getController();

            controller.setKasir(kasir);

            Stage stage = (Stage)
                txtUsername.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("BIOSKOP III - Penjualan");
            stage.setMaximized(true);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            lblPesan.setText(
                "Terjadi kesalahan: " + e.getMessage()
            );
        }
    }
}