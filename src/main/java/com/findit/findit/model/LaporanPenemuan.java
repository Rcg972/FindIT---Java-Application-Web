package com.findit.findit.model;

import java.time.LocalDateTime;

public class LaporanPenemuan extends LaporanBarang {
    private String lokasiPenyimpanan;

    public LaporanPenemuan() {
        super();
    }

    public LaporanPenemuan(
            String idLaporan,
            String namaBarang,
            String kategori,
            String lokasi,
            String deskripsi,
            LocalDateTime tanggal,
            String urlFoto,
            StatusLaporan status,
            Pengguna pelapor,
            String lokasiPenyimpanan) {
        super(idLaporan, namaBarang, kategori, lokasi, deskripsi, tanggal, urlFoto, status, pelapor);
        this.lokasiPenyimpanan = lokasiPenyimpanan;
    }

    public String getInfoPenyimpanan() {
        if (lokasiPenyimpanan == null || lokasiPenyimpanan.trim().isEmpty()) {
            return "Disimpan oleh penemu / belum dititipkan ke pos";
        }
        return "Disimpan di: " + lokasiPenyimpanan;
    }

    @Override
    public String getDetailLaporan() {
        return String.format(
                "[PENEMUAN - %s] %s (%s) | Ditemukan di: %s | Status: %s | %s",
                idLaporan, namaBarang, kategori, lokasi,
                status != null ? status.getLabel() : "-", getInfoPenyimpanan());
    }

    @Override
    public String getJenisLaporan() {
        return "PENEMUAN";
    }

    public String getLokasiPenyimpanan() {
        return lokasiPenyimpanan;
    }

    public void setLokasiPenyimpanan(String lokasiPenyimpanan) {
        this.lokasiPenyimpanan = lokasiPenyimpanan;
    }
}
