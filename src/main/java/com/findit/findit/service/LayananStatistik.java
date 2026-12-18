package com.findit.findit.service;

import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.StatusLaporan;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LayananStatistik {
    private List<LaporanBarang> daftarLaporan = new ArrayList<>();

    public LayananStatistik() {
    }

    public LayananStatistik(List<LaporanBarang> daftarLaporan) {
        this.daftarLaporan = daftarLaporan != null ? new ArrayList<>(daftarLaporan) : new ArrayList<>();
    }

    public double hitungRasioPengembalian() {
        if (daftarLaporan == null || daftarLaporan.isEmpty()) {
            return 0.0;
        }
        long selesai = daftarLaporan.stream()
                .filter(l -> l != null && l.getStatus() == StatusLaporan.SELESAI)
                .count();
        double persentase = ((double) selesai / daftarLaporan.size()) * 100.0;
        return Math.round(persentase * 10.0) / 10.0;
    }

    public Map<String, Integer> getKategoriTerbanyak() {
        Map<String, Integer> frekuensi = new HashMap<>();
        if (daftarLaporan != null) {
            for (LaporanBarang laporan : daftarLaporan) {
                if (laporan != null && laporan.getKategori() != null && !laporan.getKategori().isBlank()) {
                    String kat = laporan.getKategori().trim();
                    frekuensi.put(kat, frekuensi.getOrDefault(kat, 0) + 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> terurut = new ArrayList<>(frekuensi.entrySet());
        terurut.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));

        Map<String, Integer> hasil = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : terurut) {
            hasil.put(entry.getKey(), entry.getValue());
        }
        return hasil;
    }

    public int getJumlahBelumDiklaim() {
        if (daftarLaporan == null) {
            return 0;
        }
        int jumlah = 0;
        for (LaporanBarang laporan : daftarLaporan) {
            if (laporan instanceof LaporanPenemuan
                    && (laporan.getStatus() == StatusLaporan.TERBUKA
                        || laporan.getStatus() == StatusLaporan.TERVERIFIKASI)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public List<LaporanBarang> getDaftarLaporan() {
        return daftarLaporan;
    }

    public void setDaftarLaporan(List<LaporanBarang> daftarLaporan) {
        this.daftarLaporan = daftarLaporan != null ? new ArrayList<>(daftarLaporan) : new ArrayList<>();
    }
}
