/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mediaplayer;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
/**
 *
 * @author ASUS
 */
public class Mediaplayer extends Application {

    private static final String STYLE_TOMBOL =
            "-fx-background-color: #1f3a5f; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_TOMBOL_HOVER =
            "-fx-background-color: #2e86de; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_MENU =
            "-fx-background-color: #34495e; -fx-text-fill: white;";
    private static final String STYLE_MENU_HOVER =
            "-fx-background-color: #5d6d7e; -fx-text-fill: white;";

    private Stage stage;
    private Pusatmedia pusatMedia;

    private Scene sceneLogin;
    private Scene sceneDashboard;

    private BorderPane rootDashboard;
    private VBox panelPlaylist;
    private VBox panelTambah;
    private VBox panelPutar;

    private Label lblStatus;
    private TextField tfCari;
    private TextArea taDaftar;
    private TextArea taHasil;
    private ComboBox<String> cbPengguna;
    private ComboBox<String> cbMedia;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        pusatMedia = new Pusatmedia("Media Center Unila");
        pusatMedia.bukaPusatMedia();
        pusatMedia.muatDataDariFile();
        isiDataAwalJikaKosong();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        stage.setOnCloseRequest(e -> pusatMedia.simpanDataKeFile());

        tampilkanLogin();
        stage.show();
    }

    private void isiDataAwalJikaKosong() {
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
            pusatMedia.tambahPengguna(new Pengguna("USR003", "Rudi Hartono"));
        }
    }

    private void tampilkanLogin() {
        stage.setTitle("Media Player - Login Petugas");
        stage.setScene(sceneLogin);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        segarkanDaftar();
        stage.setTitle("Media Player - Dashboard " + pusatMedia.getNamaPusat());
        stage.setScene(sceneDashboard);
        stage.setResizable(true);
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("MEDIA PLAYER");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblPesan = new Label("");
        lblPesan.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setStyle(STYLE_TOMBOL);
        Button btnKeluar = new Button("Keluar");
        btnKeluar.setStyle(STYLE_TOMBOL);

        HBox barisTombol = new HBox(10, btnMasuk, btnKeluar);
        barisTombol.setAlignment(Pos.CENTER);

        Runnable prosesLogin = () -> {
            if (tfUsername.getText().equals("admin") && pfPassword.getText().equals("1234")) {
                lblPesan.setText("");
                pfPassword.clear();
                tampilkanDashboard();
            } else {
                lblPesan.setText("Username atau password salah!");
            }
        };

        btnMasuk.setOnAction(e -> prosesLogin.run());
        pfPassword.setOnAction(e -> prosesLogin.run());
        btnKeluar.setOnAction(e -> {
            pusatMedia.simpanDataKeFile();
            stage.close();
        });

        btnMasuk.setOnMouseEntered(e -> btnMasuk.setStyle(STYLE_TOMBOL_HOVER));
        btnMasuk.setOnMouseExited(e -> btnMasuk.setStyle(STYLE_TOMBOL));
        btnKeluar.setOnMouseEntered(e -> btnKeluar.setStyle(STYLE_TOMBOL_HOVER));
        btnKeluar.setOnMouseExited(e -> btnKeluar.setStyle(STYLE_TOMBOL));

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, barisTombol, lblPesan);
        return new Scene(rootLogin, 420, 360);
    }

    private Scene buatSceneDashboard() {
        lblStatus = new Label("Siap.");

        rootDashboard = new BorderPane();

        HBox navbar = new HBox(10);
        navbar.setPadding(new Insets(12, 15, 12, 15));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblNav = new Label(pusatMedia.getNamaPusat());
        lblNav.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label lblPetugas = new Label("Petugas: admin");
        lblPetugas.setStyle("-fx-text-fill: white;");
        Button btnLogout = new Button("Logout");
        btnLogout.setStyle(STYLE_TOMBOL_HOVER);
        navbar.getChildren().addAll(lblNav, spacer, lblPetugas, btnLogout);
        rootDashboard.setTop(navbar);

        btnLogout.setOnAction(e -> {
            pusatMedia.simpanDataKeFile();
            tampilkanLogin();
        });

        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(170);
        sidebar.setStyle("-fx-background-color: #2c3e50;");

        Button btnPlaylist = buatTombolMenu("Lihat Playlist");
        Button btnTambah = buatTombolMenu("Tambah Media");
        Button btnPutar = buatTombolMenu("Pemutaran");
        Button btnPengguna = buatTombolMenu("Lihat Pengguna");
        Button btnSimpan = buatTombolMenu("Simpan Data");
        sidebar.getChildren().addAll(btnPlaylist, btnTambah, btnPutar, btnPengguna, btnSimpan);
        rootDashboard.setLeft(sidebar);

        panelPlaylist = buatPanelPlaylist();
        panelTambah = buatPanelTambah();
        panelPutar = buatPanelPutar();
        rootDashboard.setCenter(panelPlaylist);

        HBox statusBar = new HBox(lblStatus);
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #dfe6e9;");
        rootDashboard.setBottom(statusBar);

        btnPlaylist.setOnAction(e -> {
            tfCari.clear();
            segarkanDaftar();
            rootDashboard.setCenter(panelPlaylist);
            setStatus("Menampilkan playlist (" + pusatMedia.getJumlahMedia() + " media).");
        });
        btnTambah.setOnAction(e -> {
            rootDashboard.setCenter(panelTambah);
            setStatus("Isi formulir untuk menambah media baru.");
        });
        btnPutar.setOnAction(e -> {
            segarkanPilihanPutar();
            rootDashboard.setCenter(panelPutar);
            setStatus("Pilih pengguna dan media yang ingin diputar.");
        });
        btnPengguna.setOnAction(e -> {
            taDaftar.setText(pusatMedia.getSemuaPenggunaTeks());
            rootDashboard.setCenter(panelPlaylist);
            setStatus("Menampilkan daftar pengguna (" + pusatMedia.getJumlahPengguna() + " pengguna).");
        });
        btnSimpan.setOnAction(e -> {
            pusatMedia.simpanDataKeFile();
            setStatus("Data berhasil disimpan ke data_pusatmedia.dat.");
        });

        return new Scene(rootDashboard, 920, 580);
    }

    private VBox buatPanelPlaylist() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        Label lblCari = new Label("Cari judul:");
        tfCari = new TextField();
        tfCari.setPromptText("Ketik untuk mencari, tekan ESC untuk menghapus...");
        tfCari.setPrefWidth(340);
        barCari.getChildren().addAll(lblCari, tfCari);

        taDaftar = new TextArea();
        taDaftar.setEditable(false);
        VBox.setVgrow(taDaftar, Priority.ALWAYS);

        Label lblTips = new Label("Tips: double-click pada daftar untuk memuat ulang playlist.");
        lblTips.setStyle("-fx-text-fill: #555555; -fx-font-size: 11px;");

        panel.getChildren().addAll(barCari, taDaftar, lblTips);

        tfCari.setOnKeyReleased(e -> {
            taDaftar.setText(pusatMedia.cariMediaLiveTeks(tfCari.getText()));
            setStatus("Live search: \"" + tfCari.getText() + "\"");
        });
        
        tfCari.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfCari.clear();
                segarkanDaftar();
                setStatus("Pencarian dihapus (ESC).");
            }
        });
        
        taDaftar.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tfCari.clear();
                segarkanDaftar();
                setStatus("Playlist dimuat ulang (double-click).");
            }
        });
        return panel;
    }

    private VBox buatPanelTambah() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(15));

        Label lblFormJudul = new Label("Tambah Media Baru");
        lblFormJudul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Lagu", "Video", "Podcast", "AudioBook");
        cbJenis.setValue("Lagu");

        TextField tfJudul = new TextField();
        tfJudul.setPromptText("Judul media...");
        TextField tfDurasi = new TextField();
        tfDurasi.setPromptText("Durasi dalam detik...");
        Label lblExtra1 = new Label("Artis:");
        TextField tfExtra1 = new TextField();
        Label lblExtra2 = new Label("Album:");
        TextField tfExtra2 = new TextField();

        form.add(new Label("Jenis:"), 0, 0);
        form.add(cbJenis, 1, 0);
        form.add(new Label("Judul:"), 0, 1);
        form.add(tfJudul, 1, 1);
        form.add(new Label("Durasi (detik):"), 0, 2);
        form.add(tfDurasi, 1, 2);
        form.add(lblExtra1, 0, 3);
        form.add(tfExtra1, 1, 3);
        form.add(lblExtra2, 0, 4);
        form.add(tfExtra2, 1, 4);

        Button btnSimpanMedia = new Button("Simpan Media");
        btnSimpanMedia.setStyle(STYLE_TOMBOL);
        panel.getChildren().addAll(lblFormJudul, form, btnSimpanMedia);

        cbJenis.setOnAction(e -> aturFormJenis(cbJenis.getValue(), lblExtra1, lblExtra2, tfExtra2));

        btnSimpanMedia.setOnMouseEntered(e -> btnSimpanMedia.setStyle(STYLE_TOMBOL_HOVER));
        btnSimpanMedia.setOnMouseExited(e -> btnSimpanMedia.setStyle(STYLE_TOMBOL));

        btnSimpanMedia.setOnAction(e -> {
            try {
                String jenis = cbJenis.getValue();
                String judul = tfJudul.getText();
                int durasi = Integer.parseInt(tfDurasi.getText().trim());

                Media baru;
                if (jenis.equals("Lagu")) {
                    baru = new Lagu(judul, durasi, tfExtra1.getText(), tfExtra2.getText());
                } else if (jenis.equals("Video")) {
                    baru = new Video(judul, durasi, tfExtra1.getText());
                } else if (jenis.equals("Podcast")) {
                    baru = new Podcast(judul, durasi, tfExtra1.getText(), Integer.parseInt(tfExtra2.getText().trim()));
                } else {
                    baru = new AudioBook(judul, durasi, tfExtra1.getText(), Integer.parseInt(tfExtra2.getText().trim()));
                }

                pusatMedia.tambahMedia(baru);
                setStatus("Sukses! " + jenis + " '" + judul + "' ditambahkan. Total media: " + pusatMedia.getJumlahMedia());

                tfJudul.clear();
                tfDurasi.clear();
                tfExtra1.clear();
                tfExtra2.clear();
                segarkanDaftar();
            } catch (NumberFormatException ex) {
                setStatus("Gagal: durasi, episode, dan jumlah bab harus berupa angka!");
            } catch (Exception ex) {
                setStatus("Gagal: " + ex.getMessage());
            }
        });

        return panel;
    }

    private VBox buatPanelPutar() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(15));

        Label lblPutarJudul = new Label("Pemutaran Media");
        lblPutarJudul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        cbPengguna = new ComboBox<>();
        cbPengguna.setPromptText("Pilih pengguna...");
        cbPengguna.setPrefWidth(280);
        cbMedia = new ComboBox<>();
        cbMedia.setPromptText("Pilih media...");
        cbMedia.setPrefWidth(280);
        form.add(new Label("Pendengar:"), 0, 0);
        form.add(cbPengguna, 1, 0);
        form.add(new Label("Media:"), 0, 1);
        form.add(cbMedia, 1, 1);

        Button btnMainkan = new Button("Putar");
        btnMainkan.setStyle(STYLE_TOMBOL);
        Button btnLog = new Button("Lihat Log Pemutaran");
        btnLog.setStyle(STYLE_TOMBOL);
        HBox barisTombol = new HBox(10, btnMainkan, btnLog);

        taHasil = new TextArea();
        taHasil.setEditable(false);
        VBox.setVgrow(taHasil, Priority.ALWAYS);

        panel.getChildren().addAll(lblPutarJudul, form, barisTombol, taHasil);

        btnMainkan.setOnAction(e -> {
            if (cbPengguna.getValue() == null || cbMedia.getSelectionModel().getSelectedIndex() < 0) {
                setStatus("Pilih pengguna dan media terlebih dahulu!");
                return;
            }
            String idPengguna = cbPengguna.getValue().split(" - ")[0];
            Pengguna pendengar = pusatMedia.getPengguna(idPengguna);
            Media itemPutar = pusatMedia.getMediaByIndex(cbMedia.getSelectionModel().getSelectedIndex());

            Transaksipemutaran.prosesPutar(pendengar, itemPutar);

            taHasil.setText("===== STRUK PEMUTARAN =====\n"
                    + "Pendengar : " + pendengar.getNama() + " (" + pendengar.getId() + ")\n"
                    + "Media     : " + itemPutar.getInfoTeks() + "\n"
                    + "Status    : Berhasil dicatat di sistem dan log_pemutaran.txt\n"
                    + "===========================");
            setStatus("Pemutaran '" + itemPutar.getJudul() + "' oleh " + pendengar.getNama() + " tercatat.");
        });

        btnLog.setOnAction(e -> {
            taHasil.setText("--- Riwayat Log Pemutaran ---\n" + pusatMedia.getLogPemutaranTeks());
            setStatus("Isi log_pemutaran.txt ditampilkan.");
        });

        return panel;
    }

    private Button buatTombolMenu(String teks) {
        Button b = new Button(teks);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(STYLE_MENU);
        // MouseEvent: efek hover
        b.setOnMouseEntered(e -> b.setStyle(STYLE_MENU_HOVER));
        b.setOnMouseExited(e -> b.setStyle(STYLE_MENU));
        return b;
    }

    private void aturFormJenis(String jenis, Label l1, Label l2, TextField t2) {
        t2.setDisable(false);
        if ("Lagu".equals(jenis)) {
            l1.setText("Artis:");
            l2.setText("Album:");
        } else if ("Video".equals(jenis)) {
            l1.setText("Resolusi:");
            l2.setText("(tidak dipakai)");
            t2.clear();
            t2.setDisable(true);
        } else if ("Podcast".equals(jenis)) {
            l1.setText("Host:");
            l2.setText("Episode:");
        } else if ("AudioBook".equals(jenis)) {
            l1.setText("Narator:");
            l2.setText("Jumlah Bab:");
        }
    }

    private void segarkanDaftar() {
        taDaftar.setText(pusatMedia.getSemuaMediaTeks());
    }

    private void segarkanPilihanPutar() {
        cbPengguna.getItems().setAll(pusatMedia.getDaftarPenggunaCombo());
        cbMedia.getItems().setAll(pusatMedia.getDaftarJudulMedia());
    }

    private void setStatus(String teks) {
        lblStatus.setText(teks);
    }

    public static void main(String[] args) {
        launch(args);
    }
}