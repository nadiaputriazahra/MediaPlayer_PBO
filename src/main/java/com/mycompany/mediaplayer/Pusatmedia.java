/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
/**
 *
 * @author ASUS
 */
public class Pusatmedia {
    private String namaPusat;
    private Speaker speakerUtama;
    
    private ArrayList<Media> daftarMedia;
    private HashMap<String, Pengguna> dataPengguna;
    
    public Pusatmedia(String namaPusat){
        this.namaPusat = namaPusat;
        this.speakerUtama = new Speaker("Speaker Utama", 100);
        this.daftarMedia = new ArrayList<>();
        this.dataPengguna = new HashMap<>();
    }
    
    public void bukaPusatMedia(){
        System.out.println("\n*** Menginisialisasi sistem " + this.namaPusat + " ***");
        speakerUtama.nyalakan();
    }
    
    public void tambahMedia(Media m){
        daftarMedia.add(m);
        System.out.println("Sukses! Media ditambahkan. (Total Media: " + daftarMedia.size() + ")");
    }
    
    public void tambahPengguna(Pengguna p){
        dataPengguna.put(p.getId(), p);
        System.out.println("Berhasil menambahkan pengguna!");
    }
    
    public void lihatSemuaMedia(){
        if (daftarMedia.isEmpty()){
            System.out.println("Belum ada media yang tersimpan.");
            return;
        }
        for (int i = 0; i < daftarMedia.size(); i++){
            System.out.print((i + 1) + ". ");
            daftarMedia.get(i).tampilkanInfo();
        }
    }
    
    public void cariMedia(String judul) throws MediaTidakDitemukanException {
        System.out.println("Mencari Media dengan Judul: " + judul);
        boolean ditemukan = false;
        for (Media m : daftarMedia) {
            if (m.getJudul().equalsIgnoreCase(judul)) {
                m.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new MediaTidakDitemukanException("Gagal: Media dengan judul '" + judul + "' tidak terdaftar.");
        }
    }
    
    public void cariPengguna(String id) {
        if (dataPengguna.containsKey(id)) {
            System.out.println("Ditemukan! Nama: " + dataPengguna.get(id).getNama());
        } else {
            System.out.println("Pengguna dengan ID tersebut tidak terdaftar.");
        }
    }
    
    public void lihatSemuaPengguna() {
        System.out.println("Total Pengguna Terdaftar: " + dataPengguna.size());
        for (Pengguna p : dataPengguna.values()) {
            System.out.println("- ID: " + p.getId() + " | Nama: " + p.getNama());
        }
    }
    
    public Pengguna getPengguna(String id) { return dataPengguna.get(id); }
    public Media getMediaByIndex(int index) { return daftarMedia.get(index); }
    public int getJumlahMedia() { return daftarMedia.size(); }
    public int getJumlahPengguna() {return dataPengguna.size(); }
    
    public void simpanDataKeFile(){
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_pusatmedia.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            
            mesinPembeku.writeObject(this.daftarMedia);
            mesinPembeku.writeObject(this.dataPengguna);
            
            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_pusatmedia.dat");
            if (!cekFile.exists()) return;
            
            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);
            
            this.daftarMedia = (ArrayList<Media>)mesinPembangkit.readObject();
            this.dataPengguna = (HashMap<String, Pengguna>)mesinPembangkit.readObject();
            
            Media.totalMediaBerhasilDibuat = this.daftarMedia.size();
            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }
    
    public void bacaLogPemutaran(){
        System.out.println("\n--- Riwayat Log Pemutaran ---");
        try {
            File fileLog = new File("log_pemutaran.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log pemutaran.");
                return;
            }
            
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }
    
    public String getNamaPusat() {
        return this.namaPusat;
    }
    
    public String getSemuaMediaTeks() {
        if (daftarMedia.isEmpty()) {
            return "Belum ada media yang tersimpan di playlist.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarMedia.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarMedia.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }
    
    public String cariMediaLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaMediaTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Media m : daftarMedia) {
            if (m.getJudul().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(m.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada media yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }
    
    public String getSemuaPenggunaTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total Pengguna Terdaftar: ").append(dataPengguna.size()).append("\n\n");
        for (Pengguna p : dataPengguna.values()) {
            sb.append("- ID: ").append(p.getId())
              .append(" | Nama: ").append(p.getNama())
              .append("\n");
        }
        return sb.toString();
    }
    
    public ArrayList<String> getDaftarPenggunaCombo() {
        ArrayList<String> hasil = new ArrayList<>();
        for (Pengguna p : dataPengguna.values()) {
            hasil.add(p.getId() + " - " + p.getNama());
        }
        return hasil;
    }
    
    public ArrayList<String> getDaftarJudulMedia() {
        ArrayList<String> hasil = new ArrayList<>();
        for (int i = 0; i < daftarMedia.size(); i++) {
            hasil.add((i + 1) + ". " + daftarMedia.get(i).getJudul());
        }
        return hasil;
    }
    
    public String getLogPemutaranTeks() {
        File fileLog = new File("log_pemutaran.txt");
        if (!fileLog.exists()) {
            return "Belum ada log pemutaran.";
        }
        StringBuilder sb = new StringBuilder();
        try {
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            return "Gagal membuka file log.";
        }
        return sb.toString();
    }
    
    public boolean isJudulSudahAda(String judul) {
        for (Media m : daftarMedia) {
            if (m.getJudul().equalsIgnoreCase(judul)) {
                return true;
            }
        }
        return false;
    }
    
    public void hapusMedia(int index) {
        daftarMedia.remove(index);
    }
    
    public ArrayList<String> getDaftarInfoMedia() {
        ArrayList<String> hasil = new ArrayList<>();
        for (Media m : daftarMedia) {
            hasil.add(String.format("[%s] %s | %d detik | %s",
                    m.getClass().getSimpleName(), m.getJudul(), m.getDurasiDetik(), m.getKategori()));
        }
        return hasil;
    }
    
}



