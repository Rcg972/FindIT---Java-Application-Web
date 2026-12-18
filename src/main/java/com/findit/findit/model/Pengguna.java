package com.findit.findit.model;

public abstract class Pengguna {
    protected String idPengguna;
    protected String nama;
    protected String email;
    protected String kataSandi;

    protected Pengguna() {
    }

    protected Pengguna(String idPengguna, String nama, String email, String kataSandi) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
        this.kataSandi = kataSandi;
    }

    public String getProfil() {
        return String.format("%s (%s) - [%s]", nama, email, getHakAkses());
    }

    public abstract String getHakAkses();

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public void setKataSandi(String kataSandi) {
        this.kataSandi = kataSandi;
    }
}
