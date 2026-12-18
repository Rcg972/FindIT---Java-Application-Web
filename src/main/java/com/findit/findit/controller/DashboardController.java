package com.findit.findit.controller;

import com.findit.findit.dao.JdbcConnectionManager;
import com.findit.findit.model.KlaimBarang;
import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanKehilangan;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.StatusKlaim;
import com.findit.findit.service.FindItFacadeService;
import com.findit.findit.service.LayananStatistik;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final FindItFacadeService findItService;
    private final JdbcConnectionManager jdbcConnectionManager;

    public DashboardController(FindItFacadeService findItService, JdbcConnectionManager jdbcConnectionManager) {
        this.findItService = findItService;
        this.jdbcConnectionManager = jdbcConnectionManager;
    }

    @GetMapping({"/", "/dashboard"})
    public String halamanDashboard(Model model) {
        LayananStatistik statistik = findItService.muatLayananStatistikTerbaru();
        List<LaporanBarang> semuaLaporan = statistik.getDaftarLaporan();

        long totalKehilangan = semuaLaporan.stream().filter(l -> l instanceof LaporanKehilangan).count();
        long totalPenemuan = semuaLaporan.stream().filter(l -> l instanceof LaporanPenemuan).count();

        List<KlaimBarang> semuaKlaim = findItService.getSemuaKlaim();
        long klaimMenunggu = semuaKlaim.stream().filter(k -> k.getStatus() == StatusKlaim.MENUNGGU).count();

        model.addAttribute("rasioPengembalian", statistik.hitungRasioPengembalian());
        model.addAttribute("kategoriTerbanyak", statistik.getKategoriTerbanyak());
        model.addAttribute("jumlahBelumDiklaim", statistik.getJumlahBelumDiklaim());
        model.addAttribute("totalLaporan", semuaLaporan.size());
        model.addAttribute("totalKehilangan", totalKehilangan);
        model.addAttribute("totalPenemuan", totalPenemuan);
        model.addAttribute("klaimMenunggu", klaimMenunggu);
        model.addAttribute("laporanTerbaru", semuaLaporan.stream().limit(6).toList());
        model.addAttribute("catatanTerbaru", findItService.getSemuaCatatanAktivitas().stream().limit(5).toList());
        model.addAttribute("dbConnected", jdbcConnectionManager.isDatabaseConnected());
        return "dashboard";
    }
}
