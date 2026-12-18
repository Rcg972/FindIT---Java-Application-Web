package com.findit.findit.exception;

public class ValidasiInputException extends Exception {
    private final String namaField;

    public ValidasiInputException(String namaField, String pesan) {
        super(pesan);
        this.namaField = namaField;
    }

    public String getNamaField() {
        return namaField;
    }
}
