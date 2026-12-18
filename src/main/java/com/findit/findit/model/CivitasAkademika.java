package com.findit.findit.model;

import com.findit.findit.exception.KlaimTidakValidException;
import com.findit.findit.exception.ValidasiInputException;
import java.util.UUID;

public class CivitasAkademika extends Pengguna {
    private String nomorIdentitas;
    private String kategoriPengguna;
    private String unitAtauProdi;

    public CivitasAkademika() {
        super();
    }

    public CivitasAkademika(
            String idPengguna,
            String nama,
            String email,
            String kataSandi,
            String nomorIdentitas,
            String kategoriPengguna,
            String unitAtauProdi) {
        super(idPengguna, nama, email, kataSandi);
        this.nomorIdentitas = nomorIdentitas;
        this.kategoriPengguna = kategoriPengguna;
        this.unitAtauProdi = unitAtauProdi;
    }

    public KlaimBarang ajukanKlaim(LaporanPenemuan laporan, String deskripsiBukti)
            throws ValidasiInputException, KlaimTidakValidException {
        if (laporan == null) {
            throw new KlaimTidakValidException("Laporan penemuan yang diklaim tidak valid.");
        }
        if (laporan.getStatus() == StatusLaporan.SELESAI) {
            throw new KlaimTidakValidException("Barang temuan ini sudah selesai dikembalikan dan tidak dapat diklaim lagi.");
        }
        if (deskripsiBukti == null || deskripsiBukti.trim().length() < 10) {
            throw new ValidasiInputException(
                    "deskripsiBukti",
                    "Deskripsi bukti kepemilikan wajib diisi minimal 10 karakter (sebutkan ciri khusus/isi barang).");
        }

        String idKlaimBaru = "KLM-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return new KlaimBarang(idKlaimBaru, this, laporan, deskripsiBukti.trim(), StatusKlaim.MENUNGGU);
    }

    @Override
    public String getHakAkses() {
        return "CIVITAS_AKADEMIKA";
    }

    public String getNomorIdentitas() {
        return nomorIdentitas;
    }

    public void setNomorIdentitas(String nomorIdentitas) {
        this.nomorIdentitas = nomorIdentitas;
    }

    public String getKategoriPengguna() {
        return kategoriPengguna;
    }

    public void setKategoriPengguna(String kategoriPengguna) {
        this.kategoriPengguna = kategoriPengguna;
    }

    public String getUnitAtauProdi() {
        return unitAtauProdi;
    }

    public void setUnitAtauProdi(String unitAtauProdi) {
        this.unitAtauProdi = unitAtauProdi;
    }
}
