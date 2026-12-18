package com.findit.findit.controller;

import com.findit.findit.exception.AksesDitolakException;
import com.findit.findit.exception.DataTidakDitemukanException;
import com.findit.findit.exception.ValidasiInputException;
import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanKehilangan;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.Pengguna;
import com.findit.findit.service.FindItFacadeService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/laporan")
public class LaporanController {
    private final FindItFacadeService findItService;

    private static final List<String> DAFTAR_KATEGORI = List.of(
            "Dokumen & Identitas",
            "Elektronik",
            "Kunci & Aksesoris",
            "Perlengkapan Pribadi",
            "Buku & Alat Kuliah",
            "Lainnya"
    );

    public LaporanController(FindItFacadeService findItService) {
        this.findItService = findItService;
    }

    @GetMapping
    public String daftarLaporan(
            @RequestParam(required = false, defaultValue = "") String kataKunci,
            @RequestParam(required = false, defaultValue = "SEMUA") String jenis,
            @RequestParam(required = false, defaultValue = "SEMUA") String kategori,
            Model model) {
        List<LaporanBarang> hasil = findItService.cariLaporan(kataKunci, jenis, kategori);
        model.addAttribute("daftarLaporan", hasil);
        model.addAttribute("kataKunci", kataKunci);
        model.addAttribute("filterJenis", jenis);
        model.addAttribute("filterKategori", kategori);
        model.addAttribute("opsiKategori", DAFTAR_KATEGORI);
        return "laporan-list";
    }

    @GetMapping("/buat")
    public String formBuatLaporan(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute(GlobalControllerAdvice.SESSION_USER_KEY);
        if (!(user instanceof Pengguna)) {
            redirectAttributes.addFlashAttribute("pesanError", "Silakan login terlebih dahulu untuk membuat laporan barang.");
            return "redirect:/login";
        }
        model.addAttribute("opsiKategori", DAFTAR_KATEGORI);
        return "laporan-form";
    }

    @PostMapping("/buat")
    public String simpanLaporanBaru(
            @RequestParam String jenisLaporan,
            @RequestParam String namaBarang,
            @RequestParam String kategori,
            @RequestParam String lokasi,
            @RequestParam String deskripsi,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime tanggal,
            @RequestParam(required = false) String urlFoto,
            @RequestParam(required = false) String imbalan,
            @RequestParam(required = false) String lokasiPenyimpanan,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Pengguna pelapor = (Pengguna) session.getAttribute(GlobalControllerAdvice.SESSION_USER_KEY);
        try {
            LaporanBarang baru = findItService.buatLaporanBaru(
                    pelapor, jenisLaporan, namaBarang, kategori, lokasi,
                    deskripsi, tanggal, urlFoto, imbalan, lokasiPenyimpanan);
            redirectAttributes.addFlashAttribute(
                    "pesanSukses",
                    "Laporan " + baru.getIdLaporan() + " (" + baru.getNamaBarang() + ") berhasil diterbitkan.");
            return "redirect:/laporan/" + baru.getIdLaporan();
        } catch (ValidasiInputException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
            return "redirect:/laporan/buat";
        }
    }

    @GetMapping("/{id}")
    public String detailLaporan(@PathVariable String id, Model model) throws DataTidakDitemukanException {
        LaporanBarang laporan = findItService.getLaporanById(id);
        model.addAttribute("laporan", laporan);
        model.addAttribute("detailRingkasPolymorphic", laporan.getDetailLaporan());
        model.addAttribute("riwayatCatatan", findItService.getCatatanByLaporan(id));

        if (laporan instanceof LaporanKehilangan kehilangan) {
            Map<LaporanPenemuan, Double> rekomendasi = findItService.getRekomendasiSmartMatch(kehilangan);
            model.addAttribute("rekomendasiSmartMatch", rekomendasi);
            model.addAttribute("infoSpesifik", kehilangan.getInfoImbalan());
        } else if (laporan instanceof LaporanPenemuan penemuan) {
            model.addAttribute("daftarKlaimBarang", findItService.getKlaimByLaporan(id));
            model.addAttribute("infoSpesifik", penemuan.getInfoPenyimpanan());
        }
        return "laporan-detail";
    }

    @PostMapping("/{id}/verifikasi-fisik")
    public String verifikasiFisikPetugas(
            @PathVariable String id,
            HttpSession session,
            RedirectAttributes redirectAttributes) throws DataTidakDitemukanException {
        Pengguna user = (Pengguna) session.getAttribute(GlobalControllerAdvice.SESSION_USER_KEY);
        try {
            findItService.verifikasiPenitipanBarangOlehPetugas(user, id);
            redirectAttributes.addFlashAttribute("pesanSukses", "Status barang berhasil diperbarui menjadi TERVERIFIKASI di pos keamanan.");
        } catch (AksesDitolakException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
        }
        return "redirect:/laporan/" + id;
    }

    @PostMapping("/{id}/hapus")
    public String hapusLaporan(
            @PathVariable String id,
            HttpSession session,
            RedirectAttributes redirectAttributes) throws DataTidakDitemukanException {
        Pengguna user = (Pengguna) session.getAttribute(GlobalControllerAdvice.SESSION_USER_KEY);
        if (user == null) {
            redirectAttributes.addFlashAttribute("pesanError", "Silakan masuk terlebih dahulu untuk menghapus laporan.");
            return "redirect:/login";
        }
        try {
            findItService.hapusLaporan(user, id);
            redirectAttributes.addFlashAttribute("pesanSukses", "Laporan " + id + " telah dihapus.");
            return "redirect:/laporan";
        } catch (AksesDitolakException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
            return "redirect:/laporan/" + id;
        }
    }
}
