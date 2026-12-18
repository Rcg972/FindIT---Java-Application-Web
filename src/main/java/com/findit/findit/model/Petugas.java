package com.findit.findit.model;

import com.findit.findit.exception.KlaimTidakValidException;
import com.findit.findit.service.PencatatAktivitas;

public class Petugas extends Pengguna {
    private String idPetugas;
    private String unitKerja;

    public Petugas() {
        super();
    }

    public Petugas(
            String idPengguna,
            String nama,
            String email,
            String kataSandi,
            String idPetugas,
            String unitKerja) {
        super(idPengguna, nama, email, kataSandi);
        this.idPetugas = idPetugas;
        this.unitKerja = unitKerja;
    }

    public void verifikasiKlaim(KlaimBarang klaim, Boolean disetujui, PencatatAktivitas pencatat)
            throws KlaimTidakValidException {
        if (klaim == null) {
            throw new KlaimTidakValidException("Data klaim tidak ditemukan untuk diverifikasi.");
        }
        if (klaim.getStatus() != StatusKlaim.MENUNGGU) {
            throw new KlaimTidakValidException("Klaim " + klaim.getIdKlaim() + " sudah pernah diverifikasi sebelumnya.");
        }
        if (disetujui == null) {
            throw new KlaimTidakValidException("Keputusan verifikasi (setujui/tolak) harus dipilih.");
        }

        String idLaporanTarget = klaim.getLaporan() != null ? klaim.getLaporan().getIdLaporan() : "-";
        if (Boolean.TRUE.equals(disetujui)) {
            klaim.setujui();
            if (pencatat != null) {
                pencatat.catatAktivitas(
                        this,
                        "Menyetujui klaim " + klaim.getIdKlaim() + " oleh " + klaim.getPengklaim().getNama(),
                        idLaporanTarget);
            }
        } else {
            klaim.tolak();
            if (pencatat != null) {
                pencatat.catatAktivitas(
                        this,
                        "Menolak klaim " + klaim.getIdKlaim() + " oleh " + klaim.getPengklaim().getNama(),
                        idLaporanTarget);
            }
        }
    }

    @Override
    public String getHakAkses() {
        return "PETUGAS";
    }

    public String getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(String idPetugas) {
        this.idPetugas = idPetugas;
    }

    public String getUnitKerja() {
        return unitKerja;
    }

    public void setUnitKerja(String unitKerja) {
        this.unitKerja = unitKerja;
    }
}
