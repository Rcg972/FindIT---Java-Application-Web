package com.findit.findit.controller;

import com.findit.findit.exception.AksesDitolakException;
import com.findit.findit.exception.DataTidakDitemukanException;
import com.findit.findit.exception.KlaimTidakValidException;
import com.findit.findit.exception.ValidasiInputException;
import com.findit.findit.model.KlaimBarang;
import com.findit.findit.model.Pengguna;
import com.findit.findit.service.FindItFacadeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/klaim")
public class KlaimController {
    private final FindItFacadeService findItService;

    public KlaimController(FindItFacadeService findItService) {
        this.findItService = findItService;
    }

    @GetMapping
    public String daftarKlaim(Model model) {
        model.addAttribute("daftarKlaim", findItService.getSemuaKlaim());
        return "klaim-panel";
    }

    @PostMapping("/ajukan")
    public String ajukanKlaim(
            @RequestParam String idLaporan,
            @RequestParam String deskripsiBukti,
            HttpSession session,
            RedirectAttributes redirectAttributes) throws DataTidakDitemukanException {
        Pengguna user = (Pengguna) session.getAttribute(GlobalControllerAdvice.SESSION_USER_KEY);
        if (user == null) {
            redirectAttributes.addFlashAttribute("pesanError", "Silakan login sebagai Civitas Akademika untuk mengajukan klaim.");
            return "redirect:/login";
        }
        try {
            KlaimBarang klaim = findItService.prosesPengajuanKlaim(user, idLaporan, deskripsiBukti);
            redirectAttributes.addFlashAttribute(
                    "pesanSukses",
                    "Pengajuan klaim " + klaim.getIdKlaim() + " berhasil dikirim dan menunggu verifikasi Petugas.");
        } catch (AksesDitolakException | ValidasiInputException | KlaimTidakValidException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
        }
        return "redirect:/laporan/" + idLaporan;
    }

    @PostMapping("/{idKlaim}/verifikasi")
    public String verifikasiKlaim(
            @PathVariable String idKlaim,
            @RequestParam boolean disetujui,
            HttpSession session,
            RedirectAttributes redirectAttributes) throws DataTidakDitemukanException {
        Pengguna user = (Pengguna) session.getAttribute(GlobalControllerAdvice.SESSION_USER_KEY);
        if (user == null) {
            redirectAttributes.addFlashAttribute("pesanError", "Silakan login sebagai Petugas untuk memverifikasi klaim.");
            return "redirect:/login";
        }
        try {
            findItService.prosesVerifikasiKlaim(user, idKlaim, disetujui);
            redirectAttributes.addFlashAttribute(
                    "pesanSukses",
                    "Klaim " + idKlaim + " telah " + (disetujui ? "disetujui" : "ditolak") + ".");
        } catch (AksesDitolakException | KlaimTidakValidException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
        }
        return "redirect:/klaim";
    }
}
