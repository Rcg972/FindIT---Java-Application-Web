package com.findit.findit.service;

import com.findit.findit.model.LaporanKehilangan;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.StatusLaporan;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LayananPencocokan {
    private double ambangBatasSkor = 0.50;

    public LayananPencocokan() {
    }

    public LayananPencocokan(double ambangBatasSkor) {
        this.ambangBatasSkor = ambangBatasSkor;
    }

    public List<LaporanPenemuan> cariPotensiKecocokan(
            LaporanKehilangan laporanHilang,
            List<LaporanPenemuan> daftarPenemuan) {
        Map<LaporanPenemuan, Double> hasilSkor = cariPotensiKecocokanDenganSkor(laporanHilang, daftarPenemuan);
        return new ArrayList<>(hasilSkor.keySet());
    }

    public Map<LaporanPenemuan, Double> cariPotensiKecocokanDenganSkor(
            LaporanKehilangan laporanHilang,
            List<LaporanPenemuan> daftarPenemuan) {
        Map<LaporanPenemuan, Double> petaSkor = new LinkedHashMap<>();
        if (laporanHilang == null || daftarPenemuan == null || daftarPenemuan.isEmpty()) {
            return petaSkor;
        }

        List<Map.Entry<LaporanPenemuan, Double>> kandidat = new ArrayList<>();
        for (LaporanPenemuan temuan : daftarPenemuan) {
            if (temuan == null || temuan.getStatus() == StatusLaporan.SELESAI) {
                continue;
            }
            double skor = laporanHilang.hitungSkorKecocokan(temuan);
            if (skor >= ambangBatasSkor) {
                kandidat.add(Map.entry(temuan, skor));
            }
        }

        kandidat.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        for (Map.Entry<LaporanPenemuan, Double> entry : kandidat) {
            petaSkor.put(entry.getKey(), entry.getValue());
        }
        return petaSkor;
    }

    public double getAmbangBatasSkor() {
        return ambangBatasSkor;
    }

    public void setAmbangBatasSkor(double ambangBatasSkor) {
        this.ambangBatasSkor = ambangBatasSkor;
    }
}
