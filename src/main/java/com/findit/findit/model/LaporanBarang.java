package com.findit.findit.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public abstract class LaporanBarang implements Pencarian, Pencocokan {
    protected String idLaporan;
    protected String namaBarang;
    protected String kategori;
    protected String lokasi;
    protected String deskripsi;
    protected LocalDateTime tanggal;
    protected String urlFoto;
    protected StatusLaporan status;
    protected Pengguna pelapor;

    protected LaporanBarang() {
    }

    protected LaporanBarang(
            String idLaporan,
            String namaBarang,
            String kategori,
            String lokasi,
            String deskripsi,
            LocalDateTime tanggal,
            String urlFoto,
            StatusLaporan status,
            Pengguna pelapor) {
        this.idLaporan = idLaporan;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.lokasi = lokasi;
        this.deskripsi = deskripsi;
        this.tanggal = tanggal;
        this.urlFoto = urlFoto;
        this.status = status;
        this.pelapor = pelapor;
    }

    public abstract String getDetailLaporan();

    public abstract String getJenisLaporan();

    public void perbaruiStatus(StatusLaporan status) {
        if (status != null) {
            this.status = status;
        }
    }

    @Override
    public boolean cocokkanKataKunci(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return true;
        }
        String kueri = kataKunci.trim().toLowerCase(Locale.ROOT);
        return mengandungTeks(namaBarang, kueri)
                || mengandungTeks(kategori, kueri)
                || mengandungTeks(lokasi, kueri)
                || mengandungTeks(deskripsi, kueri)
                || mengandungTeks(idLaporan, kueri);
    }

    @Override
    public double hitungSkorKecocokan(LaporanBarang laporanLain) {
        if (laporanLain == null) {
            return 0.0;
        }

        // 1. Skor Kategori (Bobot 35%)
        double skorKategori = 0.0;
        if (this.kategori != null && laporanLain.kategori != null
                && this.kategori.trim().equalsIgnoreCase(laporanLain.kategori.trim())) {
            skorKategori = 1.0;
        }

        // 2. Skor Kemiripan Kata Kunci Nama & Deskripsi berbasis Java Collection Set (Bobot 30%)
        Set<String> tokenA = ekstrakTokenKata(this.namaBarang, this.deskripsi);
        Set<String> tokenB = ekstrakTokenKata(laporanLain.namaBarang, laporanLain.deskripsi);
        double skorTeks = hitungJaccardSimilarity(tokenA, tokenB);

        // 3. Skor Lokasi Kampus (Bobot 20%)
        double skorLokasi = 0.0;
        if (this.lokasi != null && laporanLain.lokasi != null) {
            String lokA = this.lokasi.trim().toLowerCase(Locale.ROOT);
            String lokB = laporanLain.lokasi.trim().toLowerCase(Locale.ROOT);
            if (lokA.equals(lokB)) {
                skorLokasi = 1.0;
            } else {
                Set<String> setLokA = ekstrakTokenKata(lokA, "");
                Set<String> setLokB = ekstrakTokenKata(lokB, "");
                Set<String> irisanLok = new HashSet<>(setLokA);
                irisanLok.retainAll(setLokB);
                if (!irisanLok.isEmpty()) {
                    skorLokasi = 0.65;
                }
            }
        }

        // 4. Skor Kewajaran Rentang Tanggal (Bobot 15%)
        double skorWaktu = 0.5;
        if (this.tanggal != null && laporanLain.tanggal != null) {
            LocalDateTime tglHilang = (this instanceof LaporanKehilangan) ? this.tanggal : laporanLain.tanggal;
            LocalDateTime tglTemu = (this instanceof LaporanPenemuan) ? this.tanggal : laporanLain.tanggal;
            long selisihJam = Duration.between(tglHilang, tglTemu).toHours();
            if (selisihJam >= -24 && selisihJam <= 24 * 7) {
                skorWaktu = 1.0;
            } else if (selisihJam > 24 * 7 && selisihJam <= 24 * 30) {
                skorWaktu = 0.6;
            } else {
                skorWaktu = 0.0;
            }
        }

        double total = (0.35 * skorKategori) + (0.30 * skorTeks) + (0.20 * skorLokasi) + (0.15 * skorWaktu);
        return Math.round(total * 100.0) / 100.0;
    }

    private boolean mengandungTeks(String sumber, String kueri) {
        return sumber != null && sumber.toLowerCase(Locale.ROOT).contains(kueri);
    }

    private Set<String> ekstrakTokenKata(String teks1, String teks2) {
        String gabungan = ((teks1 == null ? "" : teks1) + " " + (teks2 == null ? "" : teks2))
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ");
        Set<String> stopWords = Set.of("di", "ke", "dari", "yang", "dan", "atau", "ada", "warna", "barang", "milik");
        Set<String> hasil = new HashSet<>();
        Arrays.stream(gabungan.split("\\s+"))
                .filter(kata -> kata.length() > 1 && !stopWords.contains(kata))
                .forEach(hasil::add);
        return hasil;
    }

    private double hitungJaccardSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        Set<String> irisan = new HashSet<>(a);
        irisan.retainAll(b);

        Set<String> gabungan = new HashSet<>(a);
        gabungan.addAll(b);

        if (gabungan.isEmpty()) {
            return 0.0;
        }
        // Bonus jika ada token nama kunci utama yang beririsan
        double jaccard = (double) irisan.size() / gabungan.size();
        return Math.min(1.0, jaccard * 1.35);
    }

    public String getIdLaporan() {
        return idLaporan;
    }

    public void setIdLaporan(String idLaporan) {
        this.idLaporan = idLaporan;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }

    public StatusLaporan getStatus() {
        return status;
    }

    public void setStatus(StatusLaporan status) {
        this.status = status;
    }

    public Pengguna getPelapor() {
        return pelapor;
    }

    public void setPelapor(Pengguna pelapor) {
        this.pelapor = pelapor;
    }
}
