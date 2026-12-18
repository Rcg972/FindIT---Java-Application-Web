package com.findit.findit.controller;

import com.findit.findit.service.FindItFacadeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AktivitasController {
    private final FindItFacadeService findItService;

    public AktivitasController(FindItFacadeService findItService) {
        this.findItService = findItService;
    }

    @GetMapping("/aktivitas")
    public String halamanCatatanAktivitas(Model model) {
        model.addAttribute("daftarCatatan", findItService.getSemuaCatatanAktivitas());
        return "aktivitas-log";
    }
}
