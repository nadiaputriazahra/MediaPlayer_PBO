/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.model;


import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author ASUS
 */
public abstract class Media implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int JUDUL_MAKS_KARAKTER = 50;
    public static final int DURASI_MAKS_DETIK = 36000;
    public static final int DESKRIPSI_MAKS_KARAKTER = 100;

    private static final String NILAI_KOSONG = "-";

    public static int totalMediaBerhasilDibuat = 0;

    protected String judul;
    protected int durasiDetik;

    private String kategori;
    private LocalDate tanggalRilis;
    private String deskripsi;
    
    public Media(String judul, int durasiDetik) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul media tidak boleh kosong!");
        }
        if (judul.trim().length() > JUDUL_MAKS_KARAKTER) {
            throw new IllegalArgumentException("Judul media maksimal " + JUDUL_MAKS_KARAKTER + " karakter!");
        }
        validasiDurasi(durasiDetik);
        this.judul = judul.trim();
        this.durasiDetik = durasiDetik;
        totalMediaBerhasilDibuat++;
    }

    private static void validasiDurasi(int durasiDetik) {
        if (durasiDetik <= 0 || durasiDetik > DURASI_MAKS_DETIK) {
            throw new IllegalArgumentException(
                    "Durasi tidak valid (harus 1 sampai " + DURASI_MAKS_DETIK + " detik)!");
        }
    }

    public String getJudul() { return this.judul; }
    public int getDurasiDetik() { return this.durasiDetik; }

    public void setDurasiDetik(int durasiDetik) {
        validasiDurasi(durasiDetik);
        this.durasiDetik = durasiDetik;
    }

    public String getKategori() { return kategori == null ? NILAI_KOSONG : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public LocalDate getTanggalRilis() { return tanggalRilis; }

    public void setTanggalRilis(LocalDate tanggalRilis) {
        if (tanggalRilis != null && tanggalRilis.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal rilis tidak boleh di masa depan!");
        }
        this.tanggalRilis = tanggalRilis;
    }

    public String getDeskripsi() {
        return (deskripsi == null || deskripsi.isEmpty()) ? NILAI_KOSONG : deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        if (deskripsi != null && deskripsi.length() > DESKRIPSI_MAKS_KARAKTER) {
            throw new IllegalArgumentException("Deskripsi maksimal " + DESKRIPSI_MAKS_KARAKTER + " karakter!");
        }
        this.deskripsi = deskripsi;
    }

    protected String formatDurasi() {
        return String.format("%d:%02d", durasiDetik / 60, durasiDetik % 60);
    }

    public void tampilkanInfo() {
        System.out.printf("[Media] Judul: %-20s | Durasi: %s%n", judul, formatDurasi());
    }

    public void putar() {
        System.out.println("Memutar media: " + judul);
    }

    public abstract void hitungEstimasiKuota();

    public String getInfoTeks() {
        return String.format("Judul: %s | Durasi: %s", this.judul, formatDurasi());
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s",
                getClass().getSimpleName(), judul, formatDurasi(), getKategori());
    }
}