/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer;


import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author ASUS
 */
public abstract class Media implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String judul;
    protected int durasiDetik;

    private String kategori;
    private LocalDate tanggalRilis;
    private String deskripsi;

    public static int totalMediaBerhasilDibuat = 0;

    public Media(String judul, int durasiDetik) throws Exception {
        if (judul == null || judul.trim().isEmpty()){
            throw new Exception("Judul media tidak boleh kosong!");
        }
        if (durasiDetik <= 0){
            throw new Exception("Durasi tidak valid (harus lebih dari 0 detik)!");
        }
        this.judul = judul;
        this.durasiDetik = durasiDetik;
        totalMediaBerhasilDibuat++;
    }

    public String getJudul() { return this.judul; }
    public int getDurasiDetik() { return this.durasiDetik; }

    public void setDurasiDetik(int durasiDetik) {
        if (durasiDetik > 0) {
            this.durasiDetik = durasiDetik;
        } else {
            System.out.println("Durasi tidak valid");
        }
    }

    public String getKategori() { return kategori == null ? "-" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public LocalDate getTanggalRilis() { return tanggalRilis; }
    public void setTanggalRilis(LocalDate tanggalRilis) { this.tanggalRilis = tanggalRilis; }

    public String getDeskripsi() { return deskripsi == null || deskripsi.isEmpty() ? "-" : deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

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
}