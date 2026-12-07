package com.mycompany.wedplanmanager;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GUIWedPlan {

    private Stage stage;
    private final PengelolaWedPlan wedPlan = new PengelolaWedPlan();

    public GUIWedPlan() {
        wedPlan.muatDataDariFile();
        if (wedPlan.getJumlahPaket() == 0) {
            muatDataAwal();
        }
    }

    private void muatDataAwal() {
        wedPlan.tambahPaket(new PaketIndoor("Royal Indoor", "IND001", 25000000, 500, 20));
        wedPlan.tambahPaket(new PaketIndoor("Elegant Ballroom", "IND002", 35000000, 800, 30));
        wedPlan.tambahPaket(new PaketOutdoor("Garden Romance", "OUT001", 20000000, 1000, "Tenda Dome"));
        wedPlan.tambahPaket(new PaketOutdoor("Beach Wedding", "OUT002", 30000000, 1500, "Tenda Transparan"));
        wedPlan.tambahPaket(new PaketSemiOutdoor("Sunset Garden", "SEM001", 28000000, 600, "Kanopi Transparan"));
    }

    public void tampilkanLogin(Stage stage) {
        this.stage = stage;

        Label judul = new Label("WEDPLAN MANAGER");
        Label keterangan = new Label("Sistem Manajemen Pernikahan");

        TextField username = new TextField();
        username.setPromptText("Masukkan username");

        PasswordField password = new PasswordField();
        password.setPromptText("Masukkan password");

        Label labelUsername = new Label("Username");
        Label labelPassword = new Label("Password");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.add(labelUsername, 0, 0);
        form.add(username, 1, 0);
        form.add(labelPassword, 0, 1);
        form.add(password, 1, 1);

        Button login = new Button("Login");
        Label pesan = new Label();

        login.setOnAction(e -> {
            if (username.getText().trim().equals("admin")
                    && password.getText().equals("12345")) {
                tampilkanDashboard();
            } else {
                pesan.setText("Username atau password salah!");
            }
        });

        password.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                login.fire();
            }
        });

        judul.setOnMouseClicked(e -> {
            keterangan.setText("Selamat datang di WedPlan Manager");
        });

        VBox isi = new VBox(15);
        isi.getChildren().addAll(judul, keterangan, form, login, pesan);
        isi.setStyle("-fx-alignment: center; -fx-padding: 40;");

        BorderPane root = new BorderPane();
        root.setCenter(isi);
        root.setStyle("-fx-background-color: #F5F1E8;");

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Login - WedPlan Manager");
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.setOnCloseRequest(event -> {
            if (!DialogHelper.tampilkanKonfirmasi("Keluar Aplikasi",
                    "Simpan data sebelum menutup aplikasi?")) {
                event.consume();
                return;
            }
            wedPlan.simpanDataKeFile();
        });
        stage.show();
    }

    private void tampilkanDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/wedplanmanager/DashboardView.fxml")
            );
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setDependencies(wedPlan, () -> tampilkanLogin(stage));

            Scene scene = new Scene(root, 1000, 650);
            stage.setTitle("Dashboard - WedPlan Manager");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat View",
                    "Tidak dapat memuat DashboardView.fxml: " + e.getMessage());
        }
    }
}