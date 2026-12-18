package com.findit.findit.controller;

import com.findit.findit.exception.ValidasiInputException;
import com.findit.findit.model.Pengguna;
import com.findit.findit.service.FindItFacadeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final FindItFacadeService findItService;

    public AuthController(FindItFacadeService findItService) {
        this.findItService = findItService;
    }

    @GetMapping("/login")
    public String halamanLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String prosesLogin(
            @RequestParam String email,
            @RequestParam String kataSandi,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            Pengguna pengguna = findItService.autentikasi(email, kataSandi);
            session.setAttribute(GlobalControllerAdvice.SESSION_USER_KEY, pengguna);
            String peranLabel = "PETUGAS".equals(pengguna.getHakAkses()) ? "Petugas Kampus" : "Civitas Akademika";
            redirectAttributes.addFlashAttribute(
                    "pesanSukses",
                    "Selamat datang, " + pengguna.getNama() + " (" + peranLabel + ").");
            return "redirect:/dashboard";
        } catch (ValidasiInputException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("pesanInfo", "Anda telah keluar dari sesi FindIT.");
        return "redirect:/login";
    }
}
