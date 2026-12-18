package com.findit.findit.exception;

public class DatabaseJdbcException extends RuntimeException {
    public DatabaseJdbcException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
