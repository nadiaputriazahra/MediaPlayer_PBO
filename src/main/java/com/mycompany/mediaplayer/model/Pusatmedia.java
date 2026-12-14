/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
/**
 *
 * @author ASUS
 */
public class Pusatmedia {
    private static final String FILE_DATABASE_DEFAULT = "data_pusatmedia.dat";
    private static final String FILE_LOG_DEFAULT = "log_pemutaran.txt";
    private static final String PESAN_LOG_KOSONG = "Belum ada log pemutaran.";

    private final String namaPusat;
    private final String fileDatabase;
    private final String fileLog;

    private final Speaker speakerUtama;                
    private ArrayList<Media> daftarMedia;             
    private HashMap<String, Pengguna> dataPengguna;    

    public Pusatmedia(String namaPusat) {
        this(namaPusat, FILE_DATABASE_DEFAULT, FILE_LOG_DEFAULT);
    }

    public Pusatmedia(String namaPusat, String fileDatabase, String fileLog) {
        this.namaPusat = namaPusat;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.speakerUtama = new Speaker("Speaker Utama", 100);
        this.daftarMedia = new ArrayList<>();
        this.dataPengguna = new HashMap<>();
    }

    public String getNamaPusat() { return namaPusat; }

    public void bukaPusatMedia() {
        speakerUtama.nyalakan();
    }

    public void tambahMedia(Media baru) throws IOException {
        if (baru == null) {
            throw new IllegalArgumentException("Media tidak boleh kosong!");
        }
        for (Media m : daftarMedia) {
            if (m.getJudul().equalsIgnoreCase(baru.getJudul())) {
                throw new IllegalArgumentException("Judul \"" + baru.getJudul() + "\" sudah ada di playlist!");
            }
        }
        daftarMedia.add(baru);
        simpanDataKeFile();
    }

    public void hapusMedia(int index) throws IOException {
        if (index >= 0 && index < daftarMedia.size()) {
            daftarMedia.remove(index);
            simpanDataKeFile();
        }
    }

    public void tambahPengguna(Pengguna baru) throws IOException {
        if (baru == null || baru.getId() == null || baru.getId().isBlank()
                || baru.getNama() == null || baru.getNama().isBlank()) {
            throw new IllegalArgumentException("ID dan nama pengguna tidak boleh kosong!");
        }
        if (dataPengguna.containsKey(baru.getId())) {
            throw new IllegalArgumentException("ID " + baru.getId() + " sudah terdaftar atas nama "
                    + dataPengguna.get(baru.getId()).getNama() + "!");
        }
        dataPengguna.put(baru.getId(), baru);
        simpanDataKeFile();
    }

    public String prosesPemutaran(String idPengguna, int indexMedia) throws IOException {
        Pengguna pengguna = dataPengguna.get(idPengguna);
        if (pengguna == null) {
            throw new IllegalArgumentException("Pengguna dengan ID " + idPengguna + " tidak terdaftar!");
        }
        if (indexMedia < 0 || indexMedia >= daftarMedia.size()) {
            throw new IllegalArgumentException("Nomor media tidak valid!");
        }
        return Transaksipemutaran.prosesPutar(pengguna, daftarMedia.get(indexMedia), fileLog);
    }

    public List<Media> getDaftarMedia() {
        return Collections.unmodifiableList(daftarMedia);
    }

    public Collection<Pengguna> getDaftarPengguna() {
        return Collections.unmodifiableCollection(dataPengguna.values());
    }

    public Media getMediaByIndex(int index) { return daftarMedia.get(index); }
    public Pengguna getPengguna(String id) { return dataPengguna.get(id); }
    public int getJumlahMedia() { return daftarMedia.size(); }
    public int getJumlahPengguna() { return dataPengguna.size(); }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream keluar = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            keluar.writeObject(daftarMedia);
            keluar.writeObject(dataPengguna);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(fileDatabase);
        if (!berkas.exists()) {
            return;
        }
        try (ObjectInputStream masuk = new ObjectInputStream(new FileInputStream(berkas))) {
            daftarMedia = (ArrayList<Media>) masuk.readObject();
            dataPengguna = (HashMap<String, Pengguna>) masuk.readObject();
        }
        Media.totalMediaBerhasilDibuat = daftarMedia.size();
    }

    public String bacaLogPemutaranTeks() throws IOException {
        File berkas = new File(fileLog);
        if (!berkas.exists()) {
            return PESAN_LOG_KOSONG;
        }
        StringBuilder isi = new StringBuilder();
        try (Scanner pembaca = new Scanner(berkas)) {
            while (pembaca.hasNextLine()) {
                isi.append(pembaca.nextLine()).append("\n");
            }
        }
        return isi.toString();
    }
}