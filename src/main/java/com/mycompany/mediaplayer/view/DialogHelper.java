/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mediaplayer.view;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author ASUS
 */
public class DialogHelper {
    private static void tampilkan(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void info(String judul, String pesan)    { tampilkan(AlertType.INFORMATION, judul, pesan); }
    public static void warning(String judul, String pesan) { tampilkan(AlertType.WARNING, judul, pesan); }
    public static void error(String judul, String pesan)   { tampilkan(AlertType.ERROR, judul, pesan); }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(String judul, String header, String isi) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(isi);
        return dialog.showAndWait();
    }

    public static Optional<String> pilih(String judul, String header, List<String> pilihan) {
        if (pilihan.isEmpty()) {
            return Optional.empty();
        }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(pilihan.get(0), pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText("Pilihan:");
        return dialog.showAndWait();
    }
}
