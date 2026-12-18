package com.findit.findit.controller;

import com.findit.findit.exception.AksesDitolakException;
import com.findit.findit.exception.DataTidakDitemukanException;
import com.findit.findit.exception.DatabaseJdbcException;
import com.findit.findit.exception.KlaimTidakValidException;
import com.findit.findit.exception.ValidasiInputException;
import com.findit.findit.model.Pengguna;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {
    public static final String SESSION_USER_KEY = "PENGGUNA_AKTIF";

    @ModelAttribute("penggunaAktif")
    public Pengguna populatePenggunaAktif(HttpSession session) {
        Object user = session.getAttribute(SESSION_USER_KEY);
        return (user instanceof Pengguna p) ? p : null;
    }

    @ExceptionHandler({
            DataTidakDitemukanException.class,
            AksesDitolakException.class,
            KlaimTidakValidException.class,
            ValidasiInputException.class,
            DatabaseJdbcException.class
    })
    public String handleDomainException(Exception ex, Model model, HttpSession session) {
        model.addAttribute("penggunaAktif", populatePenggunaAktif(session));
        String judul = "Permintaan Tidak Dapat Diproses";
        if (ex instanceof DataTidakDitemukanException) {
            judul = "Data Tidak Ditemukan";
        } else if (ex instanceof AksesDitolakException) {
            judul = "Akses Tidak Diizinkan";
        } else if (ex instanceof KlaimTidakValidException || ex instanceof ValidasiInputException) {
            judul = "Periksa Kembali Data Anda";
        }
        model.addAttribute("judulError", judul);
        model.addAttribute("pesanError", ex.getMessage());
        return "error-view";
    }
}
