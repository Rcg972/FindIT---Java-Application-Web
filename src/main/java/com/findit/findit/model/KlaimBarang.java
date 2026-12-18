package com.findit.findit.model;

public class KlaimBarang {
    private String idKlaim;
    private CivitasAkademika pengklaim;
    private LaporanPenemuan laporan;
    private String deskripsiBukti;
    private StatusKlaim status;

    public KlaimBarang() {
    }

    public KlaimBarang(
            String idKlaim,
            CivitasAkademika pengklaim,
            LaporanPenemuan laporan,
            String deskripsiBukti,
            StatusKlaim status) {
        this.idKlaim = idKlaim;
        this.pengklaim = pengklaim;
        this.laporan = laporan;
        this.deskripsiBukti = deskripsiBukti;
        this.status = status;
    }

    public void setujui() {
        this.status = StatusKlaim.DISETUJUI;
        if (this.laporan != null) {
            this.laporan.perbaruiStatus(StatusLaporan.SELESAI);
        }
    }

    public void tolak() {
        this.status = StatusKlaim.DITOLAK;
    }

    public String getIdKlaim() {
        return idKlaim;
    }

    public void setIdKlaim(String idKlaim) {
        this.idKlaim = idKlaim;
    }

    public CivitasAkademika getPengklaim() {
        return pengklaim;
    }

    public void setPengklaim(CivitasAkademika pengklaim) {
        this.pengklaim = pengklaim;
    }

    public LaporanPenemuan getLaporan() {
        return laporan;
    }

    public void setLaporan(LaporanPenemuan laporan) {
        this.laporan = laporan;
    }

    public String getDeskripsiBukti() {
        return deskripsiBukti;
    }

    public void setDeskripsiBukti(String deskripsiBukti) {
        this.deskripsiBukti = deskripsiBukti;
    }

    public StatusKlaim getStatus() {
        return status;
    }

    public void setStatus(StatusKlaim status) {
        this.status = status;
    }
}
