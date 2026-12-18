package com.findit.findit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.findit.findit.config.LocalPostgresBootstrapper;
import com.findit.findit.dao.JdbcConnectionManager;
import com.findit.findit.exception.AksesDitolakException;
import com.findit.findit.exception.DataTidakDitemukanException;
import com.findit.findit.exception.ValidasiInputException;
import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanKehilangan;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.Pengguna;
import com.findit.findit.service.FindItFacadeService;
import com.findit.findit.service.LayananStatistik;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = FinditApplication.class)
class FinditApplicationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @BeforeAll
    static void startPostgresIfNeeded() {
        LocalPostgresBootstrapper.ensurePostgresRunning();
    }

    @Autowired
    private JdbcConnectionManager jdbcConnectionManager;

    @Autowired
    private FindItFacadeService findItService;

    @Test
    void testJdbcPostgresConnectionAndSeedData() {
        assertTrue(jdbcConnectionManager.isDatabaseConnected(), "Koneksi JDBC ke PostgreSQL lokal harus aktif");
        List<LaporanBarang> semuaLaporan = findItService.cariLaporan("", "SEMUA", "SEMUA");
        assertFalse(semuaLaporan.isEmpty(), "Seed data laporan_barang di PostgreSQL harus termuat");
    }

    @Test
    void testInheritancePolymorphismAndInterfaces() throws DataTidakDitemukanException {
        LaporanBarang hilang = findItService.getLaporanById("LAP-101");
        LaporanBarang temu = findItService.getLaporanById("LAP-102");

        assertTrue(hilang instanceof LaporanKehilangan);
        assertTrue(temu instanceof LaporanPenemuan);
        assertTrue(hilang.getDetailLaporan().contains("KEHILANGAN"));
        assertTrue(temu.getDetailLaporan().contains("PENEMUAN"));

        // Interface Pencarian & Pencocokan + Java Collection Set/Map
        assertTrue(hilang.cocokkanKataKunci("Dompet"));
        double skor = hilang.hitungSkorKecocokan(temu);
        assertTrue(skor >= 0.50, "Skor kecocokan Smart Match dompet TULT harus >= 0.50, aktual: " + skor);

        Map<LaporanPenemuan, Double> rekomendasi = findItService.getRekomendasiSmartMatch((LaporanKehilangan) hilang);
        assertFalse(rekomendasi.isEmpty(), "Harus menemukan rekomendasi Smart Match untuk LAP-101");
    }

    @Test
    void testCollectionsInLayananStatistik() {
        LayananStatistik statistik = findItService.muatLayananStatistikTerbaru();
        Map<String, Integer> kategoriMap = statistik.getKategoriTerbanyak();
        assertFalse(kategoriMap.isEmpty());
        assertTrue(statistik.hitungRasioPengembalian() >= 0.0);
    }

    @Test
    void testCustomExceptions() throws ValidasiInputException {
        assertThrows(DataTidakDitemukanException.class, () -> findItService.getLaporanById("LAP-TIDAK-ADA"));

        Pengguna mahasiswa = findItService.autentikasi("taufik@kampus.ac.id", "password123");
        assertEquals("CIVITAS_AKADEMIKA", mahasiswa.getHakAkses());

        // Mahasiswa tidak boleh memverifikasi klaim (harus melempar AksesDitolakException)
        assertThrows(AksesDitolakException.class,
                () -> findItService.prosesVerifikasiKlaim(mahasiswa, "KLM-201", true));

        // Bukti klaim terlalu pendek harus melempar ValidasiInputException
        assertThrows(ValidasiInputException.class,
                () -> findItService.prosesPengajuanKlaim(mahasiswa, "LAP-102", "pendek"));

        // Mahasiswa lain tidak boleh menghapus laporan milik orang lain
        Pengguna fadhil = findItService.autentikasi("fadhil@kampus.ac.id", "password123");
        assertThrows(AksesDitolakException.class,
                () -> findItService.hapusLaporan(fadhil, "LAP-101"));
    }

    @Test
    void testHapusLaporanOlehPemilikViaJdbc() throws Exception {
        Pengguna mahasiswa = findItService.autentikasi("taufik@kampus.ac.id", "password123");
        LaporanBarang temp = findItService.buatLaporanBaru(
                mahasiswa, "KEHILANGAN", "Payung Lipat Hitam", "Perlengkapan Pribadi",
                "Gedung Kuliah Lantai 1", "Payung lipat hitam polos tertinggal di dekat pintu masuk.",
                null, null, "-", null);
        findItService.hapusLaporan(mahasiswa, temp.getIdLaporan());
        assertThrows(DataTidakDitemukanException.class, () -> findItService.getLaporanById(temp.getIdLaporan()));
    }

    @Test
    void testAllMvcThymeleafViewsRenderCleanly() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        String[] routes = {
            "/dashboard", "/login", "/laporan", "/laporan/LAP-101",
            "/laporan/LAP-102", "/klaim", "/aktivitas", "/laporan/LAP-999-NOTFOUND"
        };
        for (String route : routes) {
            String html = mockMvc.perform(get(route))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            assertFalse(html.contains("<code"), "Tidak boleh ada tag <code> di halaman " + route);
            assertFalse(html.contains("verifikasiKlaim"), "Tidak boleh ada nama method Java bocor di " + route);
            assertFalse(html.contains("placehold.co"), "Tidak boleh ada gambar placeholder palsu di " + route);
        }
    }
}
