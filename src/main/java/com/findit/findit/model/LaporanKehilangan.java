package com.findit.findit.model;

import java.time.LocalDateTime;

public class LaporanKehilangan extends LaporanBarang {
    private String imbalan;

    public LaporanKehilangan() {
        super();
    }

    public LaporanKehilangan(
            String idLaporan,
            String namaBarang,
            String kategori,
            String lokasi,
            String deskripsi,
            LocalDateTime tanggal,
            String urlFoto,
            StatusLaporan status,
            Pengguna pelapor,
            String imbalan) {
        super(idLaporan, namaBarang, kategori, lokasi, deskripsi, tanggal, urlFoto, status, pelapor);
        this.imbalan = imbalan;
    }

    public String getInfoImbalan() {
        if (imbalan == null || imbalan.trim().isEmpty() || "-".equals(imbalan.trim())) {
            return "Tidak ada imbalan khusus";
        }
        return "Imbalan: " + imbalan;
    }

    @Override
    public String getDetailLaporan() {
        return String.format(
                "[KEHILANGAN - %s] %s (%s) | Lokasi terakhir: %s | Status: %s | %s",
                idLaporan, namaBarang, kategori, lokasi,
                status != null ? status.getLabel() : "-", getInfoImbalan());
    }

    @Override
    public String getJenisLaporan() {
        return "KEHILANGAN";
    }

    public String getImbalan() {
        return imbalan;
    }

    public void setImbalan(String imbalan) {
        this.imbalan = imbalan;
    }
}
