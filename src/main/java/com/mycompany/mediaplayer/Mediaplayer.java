/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mediaplayer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/**
 *
 * @author ASUS
 */
public class Mediaplayer extends Application {

    private Stage stage;
    private Pusatmedia pusatMedia;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        pusatMedia = new Pusatmedia("Media Center Unila");
        pusatMedia.muatDataDariFile();
        isiDataAwal();

        stage.setOnCloseRequest(event -> {
            if (DialogHelper.konfirmasi("Keluar Aplikasi", "Simpan data dan tutup aplikasi?")) {
                pusatMedia.simpanDataKeFile();
            } else {
                event.consume();
            }
        });

        stage.setTitle("Media Player - Login");
        stage.setScene(buatSceneLogin());
        stage.show();
    }

    private void isiDataAwal() {
        if (pusatMedia.getJumlahMedia() == 0) {
            try {
                pusatMedia.tambahMedia(new Lagu("Hati-Hati di Jalan", 210, "Tulus", "Manusia"));
                pusatMedia.tambahMedia(new Video("Belajar Java OOP", 900, "1080p"));
                pusatMedia.tambahMedia(new Podcast("Ngobrol Teknologi", 1800, "Rina", 12));
                pusatMedia.tambahMedia(new AudioBook("Laskar Pelangi", 3600, "Andi", 8));
            } catch (Exception e) {
                System.out.println("[ERROR DATA AWAL] " + e.getMessage());
            }
        }
        if (pusatMedia.getJumlahPengguna() == 0) {
            pusatMedia.tambahPengguna(new Pengguna("USR001", "Budi Santoso"));
            pusatMedia.tambahPengguna(new Pengguna("USR002", "Siti Aminah"));
        }
    }

    private Scene buatSceneLogin() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        Label lblJudul = new Label("MEDIA PLAYER UNILA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField tfUser = new TextField();
        tfUser.setPromptText("Username (admin)");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password (1234)");
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");
        Button btnMasuk = new Button("Masuk");

        Runnable login = () -> {
            lblError.setText("");
            if (tfUser.getText().trim().isEmpty() || pfPass.getText().isEmpty()) {
                lblError.setText("Username dan password wajib diisi.");
                return;
            }
            if (tfUser.getText().trim().equals("admin") && pfPass.getText().equals("1234")) {
                tampilkanDashboard();
            } else {
                DialogHelper.error("Login Gagal", "Username atau password salah!");
            }
        };

        btnMasuk.setOnAction(event -> login.run());
        pfPass.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                login.run();
            }
        });

        root.getChildren().addAll(lblJudul, tfUser, pfPass, btnMasuk, lblError);
        return new Scene(root, 360, 300);
    }

    private void tampilkanDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/mediaplayer/fxml/DashboardView.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setPusatMedia(pusatMedia);

            stage.setTitle("Media Player - Dashboard");
            stage.setScene(new Scene(root, 960, 680));
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (Exception e) {
            DialogHelper.error("Gagal Memuat Tampilan", "File FXML tidak dapat dimuat:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}