/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.model;
        
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author ASUS
 */
public final class Transaksipemutaran {

    private Transaksipemutaran() {
    }

    public static String prosesPutar(Pengguna pengguna, Media media, String fileLog) throws IOException {
        String baris = String.format("Pemutaran: %s (%s) | Media: %s%n",
                pengguna.getNama(), pengguna.getId(), media.getJudul());
        try (FileWriter penulis = new FileWriter(fileLog, true)) {
            penulis.write(baris);
        }
        return susunStruk(pengguna, media);
    }

    private static String susunStruk(Pengguna pengguna, Media media) {
        return "===== STRUK PEMUTARAN =====\n"
                + "Pendengar     : " + pengguna.getNama() + " (" + pengguna.getId() + ")\n"
                + "Media         : " + media + "\n"
                + "Dapat diunduh : " + (media instanceof Dapatdiunduh ? "Ya" : "Tidak") + "\n"
                + "Dapat dinilai : " + (media instanceof Dapatdinilai ? "Ya" : "Tidak") + "\n"
                + "Status        : Berhasil dicatat di sistem.\n"
                + "===========================";
    }
}