/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mediaplayer;

import com.mycompany.mediaplayer.controller.DashboardController;
import com.mycompany.mediaplayer.controller.LoginController;
import com.mycompany.mediaplayer.model.AudioBook;
import com.mycompany.mediaplayer.model.Lagu;
import com.mycompany.mediaplayer.model.Pengguna;
import com.mycompany.mediaplayer.model.Podcast;
import com.mycompany.mediaplayer.model.Pusatmedia;
import com.mycompany.mediaplayer.model.Video;
import com.mycompany.mediaplayer.view.DialogHelper;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
/**
 *
 * @author ASUS
 */
public class Mediaplayer extends Application {
    private static final String PATH_LOGIN_FXML = "/com/mycompany/mediaplayer/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/com/mycompany/mediaplayer/fxml/DashboardView.fxml";

    private Pusatmedia model;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        model = new Pusatmedia("Media Center Unila");
        model.bukaPusatMedia();
        muatDataAwal();

        primaryStage.setOnCloseRequest(event -> {
            if (!DialogHelper.konfirmasi("Keluar Aplikasi", "Simpan data dan tutup aplikasi?")) {
                event.consume();
                return;
            }
            try {
                model.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.error("Gagal Menyimpan", "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void muatDataAwal() {
        try {
            model.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.warning("Peringatan Muat Data", "Gagal memuat data awal dari berkas: " + e.getMessage());
        }
        try {
            isiDataContohJikaKosong();
        } catch (Exception e) {
            DialogHelper.error("Gagal Membuat Data Awal", e.getMessage());
        }
    }

    private void isiDataContohJikaKosong() throws Exception {
        if (model.getJumlahMedia() == 0) {
            model.tambahMedia(new Lagu("Hati-Hati di Jalan", 210, "Tulus", "Manusia"));
            model.tambahMedia(new Video("Belajar Java OOP", 900, "1080p"));
            model.tambahMedia(new Podcast("Ngobrol Teknologi", 1800, "Rina", 12));
            model.tambahMedia(new AudioBook("Laskar Pelangi", 3600, "Andi", 8));
        }
        if (model.getJumlahPengguna() == 0) {
            model.tambahPengguna(new Pengguna("USR001", "Budi Santoso"));
            model.tambahPengguna(new Pengguna("USR002", "Siti Aminah"));
        }
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("Media Player - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(0);
            primaryStage.setMinHeight(0);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException | IllegalStateException e) {
            DialogHelper.error("Kesalahan Memuat View", "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(model, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 960, 680);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);

            primaryStage.setTitle("Media Player - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(820);
            primaryStage.setMinHeight(540);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException | IllegalStateException e) {
            DialogHelper.error("Kesalahan Memuat View", "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}