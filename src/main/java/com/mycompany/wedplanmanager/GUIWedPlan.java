
package com.mycompany.wedplanmanager;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GUIWedPlan {

    private Stage stage;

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
            if (username.getText().equals("admin")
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
        stage.show();
    }

    private void tampilkanDashboard() {
        Label judul = new Label("Dashboard WedPlan Manager");
        Label sambutan = new Label("Selamat datang, Admin!");

        Button tombolPaket = new Button("Data Paket");
        Button tombolPelanggan = new Button("Data Pelanggan");
        Button tombolTransaksi = new Button("Transaksi");
        Button tombolLogout = new Button("Logout");

        TextArea informasi = new TextArea();
        informasi.setEditable(false);
        informasi.setText("Selamat datang di sistem WedPlan Manager.");

        ComboBox<String> pilihan = new ComboBox<>();
        pilihan.getItems().addAll("Indoor", "Outdoor", "Semi Outdoor");
        pilihan.setPromptText("Pilih jenis paket");

        tombolPaket.setOnAction(e -> {
            informasi.setText("Halaman Data Paket Pernikahan");
        });

        tombolPelanggan.setOnAction(e -> {
            informasi.setText("Halaman Data Pelanggan");
        });

        tombolTransaksi.setOnAction(e -> {
            informasi.setText("Halaman Transaksi Pernikahan");
        });

        tombolLogout.setOnAction(e -> {
            tampilkanLogin(stage);
        });

        HBox bagianAtas = new HBox(20);
        bagianAtas.getChildren().addAll(judul, sambutan);
        bagianAtas.setStyle("-fx-padding: 20; -fx-alignment: center-left;");

        VBox menu = new VBox(15);
        menu.getChildren().addAll(
                tombolPaket,
                tombolPelanggan,
                tombolTransaksi,
                tombolLogout
        );
        menu.setStyle("-fx-padding: 20;");

        VBox konten = new VBox(15);
        konten.getChildren().addAll(
                new Label("Informasi"),
                informasi,
                new Label("Kategori Paket"),
                pilihan
        );
        konten.setStyle("-fx-padding: 20;");

        GridPane ringkasan = new GridPane();
        ringkasan.setHgap(20);
        ringkasan.setVgap(10);
        ringkasan.add(new Label("Sistem Pemesanan Pernikahan"), 0, 0);

        BorderPane root = new BorderPane();
        root.setTop(bagianAtas);
        root.setLeft(menu);
        root.setCenter(konten);
        root.setBottom(ringkasan);
        root.setStyle("-fx-background-color: #F5F1E8;");

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Dashboard - WedPlan Manager");
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
