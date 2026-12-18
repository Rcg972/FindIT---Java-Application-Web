package com.findit.findit.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CatatanAktivitas {
    private String idCatatan;
    private LocalDateTime waktu;
    private String aksi;
    private String idLaporanTarget;
    private Pengguna pelaku;

    public CatatanAktivitas() {
    }

    public CatatanAktivitas(
            String idCatatan,
            LocalDateTime waktu,
            String aksi,
            String idLaporanTarget,
            Pengguna pelaku) {
        this.idCatatan = idCatatan;
        this.waktu = waktu;
        this.aksi = aksi;
        this.idLaporanTarget = idLaporanTarget;
        this.pelaku = pelaku;
    }

    public String getDetailCatatan() {
        String formatWaktu = waktu != null
                ? waktu.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
                : "-";
        String namaPelaku = pelaku != null ? pelaku.getNama() : "Sistem";
        return String.format("[%s] %s - %s (Target Laporan: %s)", formatWaktu, namaPelaku, aksi, idLaporanTarget);
    }

    public String getIdCatatan() {
        return idCatatan;
    }

    public void setIdCatatan(String idCatatan) {
        this.idCatatan = idCatatan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu = waktu;
    }

    public String getAksi() {
        return aksi;
    }

    public void setAksi(String aksi) {
        this.aksi = aksi;
    }

    public String getIdLaporanTarget() {
        return idLaporanTarget;
    }

    public void setIdLaporanTarget(String idLaporanTarget) {
        this.idLaporanTarget = idLaporanTarget;
    }

    public Pengguna getPelaku() {
        return pelaku;
    }

    public void setPelaku(Pengguna pelaku) {
        this.pelaku = pelaku;
    }
}
