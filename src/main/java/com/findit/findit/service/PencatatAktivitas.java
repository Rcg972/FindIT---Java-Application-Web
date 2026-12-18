package com.findit.findit.service;

import com.findit.findit.model.CatatanAktivitas;
import com.findit.findit.model.Pengguna;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;

@Service
public class PencatatAktivitas {
    private List<CatatanAktivitas> daftarCatatan = new ArrayList<>();
    private Consumer<CatatanAktivitas> penyimpananDatabaseCallback;

    public PencatatAktivitas() {
    }

    public void setPenyimpananDatabaseCallback(Consumer<CatatanAktivitas> callback) {
        this.penyimpananDatabaseCallback = callback;
    }

    public void catatAktivitas(Pengguna pelaku, String aksi, String idLaporan) {
        String idCatatan = "LOG-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        CatatanAktivitas catatanBaru = new CatatanAktivitas(
                idCatatan,
                LocalDateTime.now(),
                aksi,
                idLaporan,
                pelaku);
        this.daftarCatatan.add(0, catatanBaru);
        if (penyimpananDatabaseCallback != null) {
            penyimpananDatabaseCallback.accept(catatanBaru);
        }
    }

    public List<CatatanAktivitas> getCatatanByLaporan(String idLaporan) {
        List<CatatanAktivitas> hasil = new ArrayList<>();
        if (idLaporan == null) {
            return hasil;
        }
        for (CatatanAktivitas catatan : daftarCatatan) {
            if (catatan != null && idLaporan.equalsIgnoreCase(catatan.getIdLaporanTarget())) {
                hasil.add(catatan);
            }
        }
        hasil.sort(Comparator.comparing(CatatanAktivitas::getWaktu, Comparator.nullsLast(Comparator.reverseOrder())));
        return hasil;
    }

    public List<CatatanAktivitas> getDaftarCatatan() {
        return daftarCatatan;
    }

    public void setDaftarCatatan(List<CatatanAktivitas> daftarCatatan) {
        this.daftarCatatan = daftarCatatan != null ? new ArrayList<>(daftarCatatan) : new ArrayList<>();
    }
}
