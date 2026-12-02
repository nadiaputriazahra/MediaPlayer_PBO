/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.time.LocalDate;
import java.util.Optional;

/**
 *
 * @author ASUS
 */
public class DashboardController {
    @FXML private ComboBox<String> cbJenis;
    @FXML private TextField tfJudul;
    @FXML private TextField tfDurasi;
    @FXML private TextField tfInfo;
    @FXML private ToggleGroup tgKategori;
    @FXML private DatePicker dpRilis;
    @FXML private TextArea taDeskripsi;
    @FXML private CheckBox chkBenar;
    @FXML private Label lblErrorJudul;
    @FXML private Label lblErrorDurasi;
    @FXML private Label lblErrorInfo;
    @FXML private Label lblErrorRilis;
    @FXML private Label lblErrorDeskripsi;
    @FXML private Label lblStatus;
    @FXML private ListView<String> lvMedia;

    private Pusatmedia pusatMedia;

    @FXML
    public void initialize() {
        cbJenis.getItems().addAll("Lagu", "Video", "Podcast", "AudioBook");
    }

    public void setPusatMedia(Pusatmedia pusatMedia) {
        this.pusatMedia = pusatMedia;
        segarkanDaftar();
    }

    private void segarkanDaftar() {
        lvMedia.getItems().setAll(pusatMedia.getDaftarInfoMedia());
        lblStatus.setText("Total media: " + pusatMedia.getJumlahMedia());
    }

    @FXML
    private void handleJenis(ActionEvent event) {
        ComboBox<?> sumber = (ComboBox<?>) event.getSource();
        String jenis = (String) sumber.getValue();
        if (jenis == null) return;

        switch (jenis) {
            case "Lagu" -> tfInfo.setPromptText("Nama artis");
            case "Video" -> tfInfo.setPromptText("Resolusi, contoh: 1080p");
            case "Podcast" -> tfInfo.setPromptText("Nama host");
            default -> tfInfo.setPromptText("Nama narator");
        }
    }

    @FXML
    private void handleAksi(ActionEvent event) {
        Button sumberTombol = (Button) event.getSource();

        if (sumberTombol.getId().equals("btnSimpan")) {
            simpanMedia();
        } else if (sumberTombol.getId().equals("btnReset")) {
            if (DialogHelper.konfirmasi("Konfirmasi Reset", "Kosongkan seluruh isian formulir?")) {
                resetForm();
            }
        }
    }

    @FXML
    private void handleEnter(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            simpanMedia();
        }
    }

    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getClickCount() == 2) {
            int idx = lvMedia.getSelectionModel().getSelectedIndex();
            if (idx < 0) return;

            Media m = pusatMedia.getMediaByIndex(idx);
            String rilis = (m.getTanggalRilis() == null) ? "-" : m.getTanggalRilis().toString();
            DialogHelper.info("Detail Media",
                    "Judul     : " + m.getJudul()
                    + "\nKategori  : " + m.getKategori()
                    + "\nTgl Rilis : " + rilis
                    + "\nDeskripsi : " + m.getDeskripsi());
        }
    }

    private void simpanMedia() {
        bersihkanError();
        StringBuilder galat = new StringBuilder();

        String jenis = cbJenis.getValue();
        String judul = tfJudul.getText().trim();
        String info = tfInfo.getText().trim();
        LocalDate rilis = dpRilis.getValue();
        String deskripsi = taDeskripsi.getText().trim();

        if (jenis == null) galat.append("- Jenis media belum dipilih.\n");
        if (tgKategori.getSelectedToggle() == null) galat.append("- Kategori belum dipilih.\n");
        if (!chkBenar.isSelected()) galat.append("- Centang pernyataan data sudah benar.\n");

        if (judul.isEmpty()) {
            setError(tfJudul, lblErrorJudul, "Judul wajib diisi.");
            galat.append("- Judul kosong.\n");
        } else if (judul.length() > 50) {
            setError(tfJudul, lblErrorJudul, "Judul maksimal 50 karakter.");
            galat.append("- Judul terlalu panjang.\n");
        } else if (pusatMedia.isJudulSudahAda(judul)) {
            setError(tfJudul, lblErrorJudul, "Judul sudah ada di playlist.");
            galat.append("- Judul duplikat.\n");
        }
        
        int durasi = 0;
        try {
            durasi = Integer.parseInt(tfDurasi.getText().trim());
            if (durasi < 1 || durasi > 36000) {
                setError(tfDurasi, lblErrorDurasi, "Durasi harus 1 sampai 36000 detik.");
                galat.append("- Durasi di luar rentang.\n");
            }
        } catch (NumberFormatException e) {
            setError(tfDurasi, lblErrorDurasi, "Durasi harus berupa angka bulat.");
            galat.append("- Durasi bukan angka.\n");
        }
        
        if (info.isEmpty()) {
            setError(tfInfo, lblErrorInfo, "Info wajib diisi.");
            galat.append("- Info kosong.\n");
        } else if (!info.matches("[\\p{L}0-9 .'-]+")) {
            setError(tfInfo, lblErrorInfo, "Info hanya boleh huruf, angka, spasi, titik, dan strip.");
            galat.append("- Format info tidak valid.\n");
        }

        if (rilis == null) {
            setError(dpRilis, lblErrorRilis, "Tanggal rilis wajib dipilih.");
            galat.append("- Tanggal rilis kosong.\n");
        } else if (rilis.isAfter(LocalDate.now())) {
            setError(dpRilis, lblErrorRilis, "Tanggal rilis tidak boleh di masa depan.");
            galat.append("- Tanggal rilis di masa depan.\n");
        }
        
        if (deskripsi.length() > 100) {
            setError(taDeskripsi, lblErrorDeskripsi, "Deskripsi maksimal 100 karakter.");
            galat.append("- Deskripsi terlalu panjang.\n");
        }

        if (galat.length() > 0) {
            DialogHelper.warning("Validasi Gagal", "Periksa kembali isian berikut:\n" + galat);
            return;
        }

        try {
            Media baru;
            if (jenis.equals("Lagu")) {
                baru = new Lagu(judul, durasi, info, "Single");
            } else if (jenis.equals("Video")) {
                baru = new Video(judul, durasi, info);
            } else if (jenis.equals("Podcast")) {
                baru = new Podcast(judul, durasi, info, 1);
            } else {
                baru = new AudioBook(judul, durasi, info, 1);
            }
            baru.setKategori(((RadioButton) tgKategori.getSelectedToggle()).getText());
            baru.setTanggalRilis(rilis);
            baru.setDeskripsi(deskripsi);

            pusatMedia.tambahMedia(baru);
            segarkanDaftar();
            resetForm();
            DialogHelper.info("Berhasil", jenis + " \"" + judul + "\" berhasil ditambahkan.");
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Gagal menyimpan media: " + e.getMessage());
        }
    }

    private void setError(Control field, Label label, String pesan) {
        field.setStyle("-fx-border-color: red;");
        label.setText(pesan);
    }

    private void bersihkanError() {
        for (Control c : new Control[]{tfJudul, tfDurasi, tfInfo, dpRilis, taDeskripsi}) {
            c.setStyle("");
        }
        for (Label l : new Label[]{lblErrorJudul, lblErrorDurasi, lblErrorInfo, lblErrorRilis, lblErrorDeskripsi}) {
            l.setText("");
        }
    }

    private void resetForm() {
        bersihkanError();
        cbJenis.setValue(null);
        tfJudul.clear();
        tfDurasi.clear();
        tfInfo.clear();
        tgKategori.selectToggle(null);
        dpRilis.setValue(null);
        taDeskripsi.clear();
        chkBenar.setSelected(false);
    }

    @FXML
    private void handlePutar() {
        int idx = lvMedia.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.warning("Belum Memilih", "Pilih media pada daftar terlebih dahulu!");
            return;
        }
        Optional<String> pilihan = DialogHelper.pilih("Pemutaran", "Pilih pendengar", pusatMedia.getDaftarPenggunaCombo());
        if (pilihan.isEmpty()) return; // dialog dibatalkan atau belum ada pengguna

        Pengguna pendengar = pusatMedia.getPengguna(pilihan.get().split(" - ")[0]);
        Media media = pusatMedia.getMediaByIndex(idx);
        Transaksipemutaran.prosesPutar(pendengar, media);
        DialogHelper.info("Pemutaran Dicatat",
                pendengar.getNama() + " memutar \"" + media.getJudul() + "\".\nTercatat di log_pemutaran.txt");
    }

    @FXML
    private void handleHapus() {
        int idx = lvMedia.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.warning("Belum Memilih", "Pilih media yang ingin dihapus!");
            return;
        }
        Media media = pusatMedia.getMediaByIndex(idx);
        if (DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus \"" + media.getJudul() + "\" dari playlist?")) {
            pusatMedia.hapusMedia(idx);
            segarkanDaftar();
            DialogHelper.info("Terhapus", "Media berhasil dihapus.");
        }
    }

    @FXML
    private void handleTambahPengguna() {
        Optional<String> inputId = DialogHelper.inputTeks("Pengguna Baru", "Tambah Pengguna", "Masukkan ID (mis. USR004):");
        if (inputId.isEmpty()) return;

        String id = inputId.get().trim();
        if (id.isEmpty()) {
            DialogHelper.warning("Validasi Gagal", "ID tidak boleh kosong!");
            return;
        }
        if (pusatMedia.getPengguna(id) != null) {
            DialogHelper.error("ID Duplikat", "ID " + id + " sudah terdaftar!");
            return;
        }

        Optional<String> inputNama = DialogHelper.inputTeks("Pengguna Baru", "Tambah Pengguna", "Masukkan nama lengkap:");
        inputNama.ifPresent(nama -> {
            if (nama.trim().isEmpty()) {
                DialogHelper.warning("Validasi Gagal", "Nama tidak boleh kosong!");
            } else {
                pusatMedia.tambahPengguna(new Pengguna(id, nama.trim()));
                DialogHelper.info("Berhasil", "Pengguna " + nama.trim() + " ditambahkan.");
            }
        });
    }
}
