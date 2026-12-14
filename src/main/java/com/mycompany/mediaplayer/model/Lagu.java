/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.model;

import com.mycompany.mediaplayer.model.Dapatdiunduh;
import com.mycompany.mediaplayer.model.Dapatdinilai;

/**
 *
 * @author ASUS
 */
public class Lagu extends Media implements Dapatdiunduh, Dapatdinilai {
    private String artis;
    private String album;
    
    public Lagu(String judul, int durasiDetik, String artis, String album)throws Exception {
        super(judul, durasiDetik);
        if (artis == null || artis.trim().isEmpty()) throw new Exception("Nama artis tidak boleh kosong!");
        this.artis = artis;
        this.album = album;
    }
    
    public String getArtis() { return artis; }
    
    @Override
    public void tampilkanInfo() {
        System.out.printf("[Lagu] Judul: %-15s | Artis: %-12s | Album: %-12s | Durasi: %s%n",
                            judul, artis, album, formatDurasi());
    }
    
    @Override
    public void putar() {
        System.out.println("Memutar lagu \"" + judul + "\" oleh " + artis + " (hanya audio).");
    }
    
    @Override
    public void hitungEstimasiKuota() {
        double mb = durasiDetik / 60.0 * 1.0;
        System.out.printf("-> Estimasi Kuota: %.1f MB (audio, sekitar 1 MB / menit).%n", mb);
    }
    
    @Override
    public void prosesUnduh() {
        System.out.println("-> [PROSES UNDUH] File audio lagu disimpam ke penyimpanan offline.");
    }
    
    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN LAGU] Lagu ini mendapat rating " + bintang + "/5 bintang.");
    }
    
    @Override
    public String getInfoTeks() {
    return String.format("[Lagu] %s | Artis: %s | Album: %s | Durasi: %s",
            this.judul, this.artis, this.album, formatDurasi());
    }
}
