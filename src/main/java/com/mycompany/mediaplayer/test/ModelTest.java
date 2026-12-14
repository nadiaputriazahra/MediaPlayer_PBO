/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.test;

import com.mycompany.mediaplayer.model.AudioBook;
import com.mycompany.mediaplayer.model.Lagu;
import com.mycompany.mediaplayer.model.Media;
import com.mycompany.mediaplayer.model.Pengguna;
import com.mycompany.mediaplayer.model.Pusatmedia;
import com.mycompany.mediaplayer.model.Video;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class ModelTest {
    private static final String FILE_DB_UJI = "test_pusatmedia.dat";
    private static final String FILE_LOG_UJI = "test_log.txt";
    private static final String ID_UJI = "USR-UJI";

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST MEDIA PLAYER ===");
        hapusBerkasUji();

        try {
            Lagu lagu = new Lagu("Hati-Hati di Jalan", 210, "Tulus", "Manusia");
            assert "Hati-Hati di Jalan".equals(lagu.getJudul()) : "Judul lagu tidak sesuai";
            assert lagu.getDurasiDetik() == 210 : "Durasi lagu tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek Lagu valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        try {
            new Lagu("Durasi Nol", 0, "Artis", "Album");
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Durasi tidak valid ditolak -> " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[FAIL] TC-02: Jenis exception tidak sesuai: " + e);
        }

        try {
            new Video("A".repeat(Media.JUDUL_MAKS_KARAKTER + 1), 100, "720p");
            System.out.println("[FAIL] TC-03: Seharusnya menolak judul terlalu panjang.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Judul terlalu panjang ditolak.");
        } catch (Exception e) {
            System.out.println("[FAIL] TC-03: Jenis exception tidak sesuai: " + e);
        }

        try {
            Video video = new Video("Video Uji", 100, "720p");
            video.setTanggalRilis(LocalDate.now().plusDays(1));
            System.out.println("[FAIL] TC-04: Seharusnya menolak tanggal masa depan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-04: Tanggal rilis masa depan ditolak.");
        } catch (Exception e) {
            System.out.println("[FAIL] TC-04: Jenis exception tidak sesuai: " + e);
        }

        try {
            Pusatmedia model = new Pusatmedia("Uji Enkapsulasi", FILE_DB_UJI, FILE_LOG_UJI);
            model.tambahMedia(new Video("Video Enkapsulasi", 120, "720p"));
            assert model.getJumlahMedia() == 1 : "Jumlah media seharusnya 1";
            List<Media> readOnly = model.getDaftarMedia();
            readOnly.clear();
            System.out.println("[FAIL] TC-05: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-05: Enkapsulasi unmodifiableList & jumlah media valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        }

        try {
            Pusatmedia model = new Pusatmedia("Uji Duplikat", FILE_DB_UJI, FILE_LOG_UJI);
            model.tambahMedia(new Lagu("Judul Kembar", 100, "Artis", "Album"));
            model.tambahMedia(new Video("judul kembar", 100, "720p"));
            System.out.println("[FAIL] TC-06: Seharusnya menolak judul duplikat.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-06: Judul duplikat ditolak di Model.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        }

        try {
            Pusatmedia model = new Pusatmedia("Uji ID", FILE_DB_UJI, FILE_LOG_UJI);
            model.tambahPengguna(new Pengguna(ID_UJI, "Budi Santoso"));
            model.tambahPengguna(new Pengguna(ID_UJI, "Budi Kedua"));
            System.out.println("[FAIL] TC-07: Seharusnya menolak ID duplikat.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-07: ID pengguna duplikat ditolak di Model.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-07: " + e.getMessage());
        }

        hapusBerkasUji();
        try {
            Pusatmedia modelSimpan = new Pusatmedia("Uji I/O", FILE_DB_UJI, FILE_LOG_UJI);
            modelSimpan.tambahMedia(new AudioBook("Uji File I/O", 600, "Andi", 3));
            modelSimpan.tambahPengguna(new Pengguna(ID_UJI, "Maulana"));
            modelSimpan.prosesPemutaran(ID_UJI, 0);
            modelSimpan.simpanDataKeFile();

            Pusatmedia modelMuat = new Pusatmedia("Uji I/O", FILE_DB_UJI, FILE_LOG_UJI);
            modelMuat.muatDataDariFile();
            boolean ditemukan = modelMuat.getDaftarMedia().stream()
                    .anyMatch(m -> m.getJudul().equals("Uji File I/O"));
            assert ditemukan && modelMuat.getJumlahMedia() == 1 : "Media gagal dimuat";
            assert modelMuat.getJumlahPengguna() == 1 : "Pengguna gagal dimuat";
            assert modelMuat.bacaLogPemutaranTeks().contains(ID_UJI) : "Log pemutaran tidak tercatat";
            System.out.println("[PASS] TC-08: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-08: " + e);
        } finally {
            hapusBerkasUji();
        }
    }

    private static void hapusBerkasUji() {
        new File(FILE_DB_UJI).delete();
        new File(FILE_LOG_UJI).delete();
    }
}