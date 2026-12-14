/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.controller;

import com.mycompany.mediaplayer.model.AudioBook;
import com.mycompany.mediaplayer.model.Lagu;
import com.mycompany.mediaplayer.model.Media;
import com.mycompany.mediaplayer.model.Pengguna;
import com.mycompany.mediaplayer.model.Podcast;
import com.mycompany.mediaplayer.model.Pusatmedia;
import com.mycompany.mediaplayer.model.Video;
import com.mycompany.mediaplayer.view.DialogHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

/**
 *
 * @author ASUS
 */
public class DashboardController {
    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final String REGEX_INFO = "[\\p{L}0-9 .'-]+";
    private static final String ID_TOMBOL_SIMPAN = "btnSimpan";
    private static final String ID_TOMBOL_RESET = "btnReset";
    private static final String JENIS_LAGU = "Lagu";
    private static final String JENIS_VIDEO = "Video";
    private static final String JENIS_PODCAST = "Podcast";
    private static final String JENIS_AUDIOBOOK = "AudioBook";
    private static final String ALBUM_DEFAULT = "Single";
    private static final int NOMOR_DEFAULT = 1;
    private static final String PEMISAH_ID_NAMA = " - ";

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
    @FXML private Label lblJudulPusat;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatus;
    @FXML private Label lblStatistik;
    @FXML private ListView<Media> lvMedia;

    private Pusatmedia model;
    private Runnable onLogout;

    @FXML
    public void initialize() {
        cbJenis.getItems().addAll(JENIS_LAGU, JENIS_VIDEO, JENIS_PODCAST, JENIS_AUDIOBOOK);
    }

    public void initData(Pusatmedia model, String namaPetugas, Runnable onLogout) {
        this.model = model;
        this.onLogout = onLogout;
        lblJudulPusat.setText(model.getNamaPusat());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    public void handleSimpanData() {
        try {
            model.simpanDataKeFile();
            lblStatus.setText("Data berhasil disimpan ke berkas (Ctrl+S).");
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan", "Data gagal disimpan: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        if (DialogHelper.konfirmasi("Konfirmasi Logout", "Kembali ke halaman login?")) {
            onLogout.run();
        }
    }

    @FXML
    private void handleJenis(ActionEvent event) {
        ComboBox<?> sumber = (ComboBox<?>) event.getSource();
        String jenis = (String) sumber.getValue();
        if (jenis == null) return;

        switch (jenis) {
            case JENIS_LAGU -> tfInfo.setPromptText("Nama artis");
            case JENIS_VIDEO -> tfInfo.setPromptText("Resolusi, contoh: 1080p");
            case JENIS_PODCAST -> tfInfo.setPromptText("Nama host");
            default -> tfInfo.setPromptText("Nama narator");
        }
    }

    @FXML
    private void handleAksi(ActionEvent event) {
        Button sumberTombol = (Button) event.getSource();

        if (sumberTombol.getId().equals(ID_TOMBOL_SIMPAN)) {
            handleTambahMedia();
        } else if (sumberTombol.getId().equals(ID_TOMBOL_RESET)) {
            if (DialogHelper.konfirmasi("Konfirmasi Reset", "Kosongkan seluruh isian formulir?")) {
                resetForm();
            }
        }
    }

    @FXML
    private void handleEnter(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleTambahMedia();
        }
    }

    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getClickCount() != 2) return;

        Media media = lvMedia.getSelectionModel().getSelectedItem();
        if (media == null) return;

        String rilis = (media.getTanggalRilis() == null) ? "-" : media.getTanggalRilis().toString();
        DialogHelper.info("Detail Media",
                "Judul     : " + media.getJudul()
                + "\nKategori  : " + media.getKategori()
                + "\nTgl Rilis : " + rilis
                + "\nDeskripsi : " + media.getDeskripsi());
    }

    private void handleTambahMedia() {
        bersihkanError();
        if (!validasiForm()) return;

        try {
            Media baru = buatMediaDariForm();
            model.tambahMedia(baru);

            refreshSemuaTampilan();
            resetForm();
            DialogHelper.info("Berhasil", baru.getJudul() + " berhasil disimpan ke data_pusatmedia.dat.");
        } catch (IllegalArgumentException e) {
            // Pelanggaran aturan bisnis yang ditegakkan oleh Model
            DialogHelper.warning("Aturan Bisnis Dilanggar", e.getMessage());
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan Berkas", e.getMessage());
        } catch (Exception e) {
            DialogHelper.error("Gagal Membuat Media", e.getMessage());
        }
    }

    private boolean validasiForm() {
        StringBuilder galat = new StringBuilder();
        validasiPilihan(galat);
        validasiJudul(galat);
        validasiDurasi(galat);
        validasiInfo(galat);
        validasiTanggal(galat);

        if (galat.length() > 0) {
            DialogHelper.warning("Validasi Gagal", "Periksa kembali isian berikut:\n" + galat);
            return false;
        }
        return true;
    }

    private void validasiPilihan(StringBuilder galat) {
        if (cbJenis.getValue() == null) galat.append("- Jenis media belum dipilih.\n");
        if (tgKategori.getSelectedToggle() == null) galat.append("- Kategori belum dipilih.\n");
        if (!chkBenar.isSelected()) galat.append("- Centang pernyataan data sudah benar.\n");
    }

    private void validasiJudul(StringBuilder galat) {
        if (tfJudul.getText().trim().isEmpty()) {
            tandaiError(tfJudul, lblErrorJudul, "Judul wajib diisi.");
            galat.append("- Judul kosong.\n");
        }
    }

    private void validasiDurasi(StringBuilder galat) {
        try {
            ambilDurasi();
        } catch (NumberFormatException e) {
            tandaiError(tfDurasi, lblErrorDurasi, "Durasi harus berupa angka bulat.");
            galat.append("- Durasi bukan angka.\n");
        }
    }

    private void validasiInfo(StringBuilder galat) {
        String info = tfInfo.getText().trim();
        if (info.isEmpty()) {
            tandaiError(tfInfo, lblErrorInfo, "Info wajib diisi.");
            galat.append("- Info kosong.\n");
        } else if (!info.matches(REGEX_INFO)) {
            tandaiError(tfInfo, lblErrorInfo, "Info hanya boleh huruf, angka, spasi, titik, dan strip.");
            galat.append("- Format info tidak valid.\n");
        }
    }

    private void validasiTanggal(StringBuilder galat) {
        if (dpRilis.getValue() == null) {
            tandaiError(dpRilis, lblErrorRilis, "Tanggal rilis wajib dipilih.");
            galat.append("- Tanggal rilis kosong.\n");
        }
    }

    private int ambilDurasi() {
        return Integer.parseInt(tfDurasi.getText().trim());
    }

    private Media buatMediaDariForm() throws Exception {
        String judul = tfJudul.getText().trim();
        int durasi = ambilDurasi();
        String info = tfInfo.getText().trim();

        Media baru = switch (cbJenis.getValue()) {
            case JENIS_LAGU -> new Lagu(judul, durasi, info, ALBUM_DEFAULT);
            case JENIS_VIDEO -> new Video(judul, durasi, info);
            case JENIS_PODCAST -> new Podcast(judul, durasi, info, NOMOR_DEFAULT);
            default -> new AudioBook(judul, durasi, info, NOMOR_DEFAULT);
        };
        baru.setKategori(((RadioButton) tgKategori.getSelectedToggle()).getText());
        baru.setTanggalRilis(dpRilis.getValue());
        baru.setDeskripsi(taDeskripsi.getText().trim());
        return baru;
    }

    @FXML
    private void handleHapus() {
        int indeks = lvMedia.getSelectionModel().getSelectedIndex();
        if (indeks < 0) {
            DialogHelper.warning("Belum Dipilih", "Pilih media pada daftar terlebih dahulu.");
            return;
        }
        Media media = model.getMediaByIndex(indeks);
        if (!DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus \"" + media.getJudul() + "\" dari playlist?")) {
            return;
        }
        try {
            model.hapusMedia(indeks);
            refreshSemuaTampilan();
            DialogHelper.info("Terhapus", "Media berhasil dihapus.");
        } catch (IOException e) {
            DialogHelper.error("Gagal Menghapus", e.getMessage());
        }
    }

    @FXML
    private void handlePutar() {
        int indeks = lvMedia.getSelectionModel().getSelectedIndex();
        if (indeks < 0) {
            DialogHelper.warning("Belum Dipilih", "Pilih media pada daftar terlebih dahulu.");
            return;
        }
        Optional<String> pilihan = DialogHelper.pilih("Pemutaran", "Pilih pendengar", susunPilihanPengguna());
        if (pilihan.isEmpty()) return;

        String idPengguna = pilihan.get().split(PEMISAH_ID_NAMA)[0];
        try {
            DialogHelper.info("Struk Pemutaran", model.prosesPemutaran(idPengguna, indeks));
            lblStatus.setText("Pemutaran dicatat ke log_pemutaran.txt.");
        } catch (IllegalArgumentException e) {
            DialogHelper.warning("Pemutaran Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.error("Gagal Mencatat Log", e.getMessage());
        }
    }

    private List<String> susunPilihanPengguna() {
        List<String> hasil = new ArrayList<>();
        for (Pengguna p : model.getDaftarPengguna()) {
            hasil.add(p.getId() + PEMISAH_ID_NAMA + p.getNama());
        }
        return hasil;
    }

    @FXML
    private void handleTambahPengguna() {
        Optional<String> inputId = DialogHelper.inputTeks("Pengguna Baru", "Tambah Pengguna", "Masukkan ID (mis. USR004):");
        if (inputId.isEmpty()) return;
        Optional<String> inputNama = DialogHelper.inputTeks("Pengguna Baru", "Tambah Pengguna", "Masukkan nama lengkap:");
        if (inputNama.isEmpty()) return;

        String nama = inputNama.get().trim();
        try {
            model.tambahPengguna(new Pengguna(inputId.get().trim(), nama));
            refreshSemuaTampilan();
            DialogHelper.info("Berhasil", "Pengguna " + nama + " ditambahkan.");
        } catch (IllegalArgumentException e) {
            DialogHelper.warning("Gagal Menambah Pengguna", e.getMessage());
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan Berkas", e.getMessage());
        }
    }

    @FXML
    private void handleLihatLog() {
        try {
            DialogHelper.info("Log Pemutaran", model.bacaLogPemutaranTeks());
        } catch (IOException e) {
            DialogHelper.error("Gagal Membaca Log", e.getMessage());
        }
    }

    private void refreshSemuaTampilan() {
        lvMedia.getItems().setAll(model.getDaftarMedia());
        lblStatistik.setText("Media: " + model.getJumlahMedia() + " | Pengguna: " + model.getJumlahPengguna());
    }

    private void tandaiError(Control field, Label label, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        label.setText(pesan);
    }

    private void bersihkanError() {
        for (Control c : new Control[]{tfJudul, tfDurasi, tfInfo, dpRilis}) {
            c.setStyle("");
        }
        for (Label l : new Label[]{lblErrorJudul, lblErrorDurasi, lblErrorInfo, lblErrorRilis}) {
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
}