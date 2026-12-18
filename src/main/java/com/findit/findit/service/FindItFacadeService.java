package com.findit.findit.service;

import com.findit.findit.dao.CatatanAktivitasJdbcDAO;
import com.findit.findit.dao.KlaimJdbcDAO;
import com.findit.findit.dao.LaporanJdbcDAO;
import com.findit.findit.dao.PenggunaJdbcDAO;
import com.findit.findit.exception.AksesDitolakException;
import com.findit.findit.exception.DataTidakDitemukanException;
import com.findit.findit.exception.KlaimTidakValidException;
import com.findit.findit.exception.ValidasiInputException;
import com.findit.findit.model.CatatanAktivitas;
import com.findit.findit.model.CivitasAkademika;
import com.findit.findit.model.KlaimBarang;
import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanKehilangan;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.Pencarian;
import com.findit.findit.model.Pengguna;
import com.findit.findit.model.Petugas;
import com.findit.findit.model.StatusLaporan;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class FindItFacadeService {
    private final PenggunaJdbcDAO penggunaDAO;
    private final LaporanJdbcDAO laporanDAO;
    private final KlaimJdbcDAO klaimDAO;
    private final CatatanAktivitasJdbcDAO catatanDAO;
    private final LayananPencocokan layananPencocokan;
    private final LayananStatistik layananStatistik;
    private final PencatatAktivitas pencatatAktivitas;

    public FindItFacadeService(
            PenggunaJdbcDAO penggunaDAO,
            LaporanJdbcDAO laporanDAO,
            KlaimJdbcDAO klaimDAO,
            CatatanAktivitasJdbcDAO catatanDAO,
            LayananPencocokan layananPencocokan,
            LayananStatistik layananStatistik,
            PencatatAktivitas pencatatAktivitas) {
        this.penggunaDAO = penggunaDAO;
        this.laporanDAO = laporanDAO;
        this.klaimDAO = klaimDAO;
        this.catatanDAO = catatanDAO;
        this.layananPencocokan = layananPencocokan;
        this.layananStatistik = layananStatistik;
        this.pencatatAktivitas = pencatatAktivitas;
    }

    @PostConstruct
    public void init() {
        pencatatAktivitas.setPenyimpananDatabaseCallback(catatanDAO::insert);
    }

    public Pengguna autentikasi(String email, String kataSandi) throws ValidasiInputException {
        if (email == null || email.isBlank() || kataSandi == null || kataSandi.isBlank()) {
            throw new ValidasiInputException("login", "Email dan kata sandi wajib diisi.");
        }
        Pengguna pengguna = penggunaDAO.findByEmail(email.trim())
                .orElseThrow(() -> new ValidasiInputException("login", "Akun dengan email tersebut tidak ditemukan."));
        if (!pengguna.getKataSandi().equals(kataSandi)) {
            throw new ValidasiInputException("login", "Kata sandi yang Anda masukkan salah.");
        }
        return pengguna;
    }

    public List<Pengguna> getSemuaPenggunaDemo() {
        return penggunaDAO.findAll();
    }

    public List<LaporanBarang> cariLaporan(String kataKunci, String filterJenis, String filterKategori) {
        List<LaporanBarang> semua = laporanDAO.findAll();
        List<LaporanBarang> hasil = new ArrayList<>();

        for (LaporanBarang laporan : semua) {
            // Memanfaatkan polimorfisme Interface Pencarian
            Pencarian objekPencarian = laporan;
            boolean cocokKata = objekPencarian.cocokkanKataKunci(kataKunci);
            boolean cocokJenis = (filterJenis == null || filterJenis.isBlank() || "SEMUA".equalsIgnoreCase(filterJenis))
                    || laporan.getJenisLaporan().equalsIgnoreCase(filterJenis);
            boolean cocokKategori = (filterKategori == null || filterKategori.isBlank() || "SEMUA".equalsIgnoreCase(filterKategori))
                    || (laporan.getKategori() != null && laporan.getKategori().equalsIgnoreCase(filterKategori));

            if (cocokKata && cocokJenis && cocokKategori) {
                hasil.add(laporan);
            }
        }
        return hasil;
    }

    public LaporanBarang getLaporanById(String idLaporan) throws DataTidakDitemukanException {
        return laporanDAO.findById(idLaporan)
                .orElseThrow(() -> new DataTidakDitemukanException(
                        "Laporan dengan ID '" + idLaporan + "' tidak ditemukan di database."));
    }

    public LaporanBarang buatLaporanBaru(
            Pengguna pelapor,
            String jenisLaporan,
            String namaBarang,
            String kategori,
            String lokasi,
            String deskripsi,
            LocalDateTime tanggal,
            String urlFoto,
            String imbalan,
            String lokasiPenyimpanan) throws ValidasiInputException {
        if (pelapor == null) {
            throw new ValidasiInputException("pelapor", "Sesi pengguna tidak ditemukan. Silakan login kembali.");
        }
        if (namaBarang == null || namaBarang.trim().length() < 3) {
            throw new ValidasiInputException("namaBarang", "Nama barang wajib diisi minimal 3 karakter.");
        }
        if (kategori == null || kategori.isBlank()) {
            throw new ValidasiInputException("kategori", "Kategori barang wajib dipilih.");
        }
        if (lokasi == null || lokasi.trim().length() < 3) {
            throw new ValidasiInputException("lokasi", "Lokasi kehilangan/penemuan wajib diisi secara jelas.");
        }
        if (deskripsi == null || deskripsi.trim().length() < 10) {
            throw new ValidasiInputException("deskripsi", "Deskripsi ciri barang wajib diisi minimal 10 karakter.");
        }

        String idBaru = "LAP-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        LocalDateTime waktuFix = tanggal != null ? tanggal : LocalDateTime.now();
        String fotoFix = (urlFoto == null || urlFoto.isBlank()) ? null : urlFoto.trim();

        LaporanBarang laporanBaru;
        if ("KEHILANGAN".equalsIgnoreCase(jenisLaporan)) {
            laporanBaru = new LaporanKehilangan(
                    idBaru, namaBarang.trim(), kategori.trim(), lokasi.trim(), deskripsi.trim(),
                    waktuFix, fotoFix, StatusLaporan.TERBUKA, pelapor,
                    (imbalan == null || imbalan.isBlank()) ? "-" : imbalan.trim());
        } else {
            StatusLaporan statusAwal = (pelapor instanceof Petugas)
                    ? StatusLaporan.TERVERIFIKASI
                    : StatusLaporan.TERBUKA;
            laporanBaru = new LaporanPenemuan(
                    idBaru, namaBarang.trim(), kategori.trim(), lokasi.trim(), deskripsi.trim(),
                    waktuFix, fotoFix, statusAwal, pelapor,
                    (lokasiPenyimpanan == null || lokasiPenyimpanan.isBlank())
                            ? "Disimpan sementara oleh penemu"
                            : lokasiPenyimpanan.trim());
        }

        laporanDAO.insert(laporanBaru);
        sinkronkanCatatanAktivitas();
        pencatatAktivitas.catatAktivitas(
                pelapor,
                "Membuat laporan " + laporanBaru.getJenisLaporan() + ": " + laporanBaru.getNamaBarang(),
                laporanBaru.getIdLaporan());
        return laporanBaru;
    }

    public Map<LaporanPenemuan, Double> getRekomendasiSmartMatch(LaporanKehilangan laporanHilang) {
        List<LaporanPenemuan> daftarPenemuan = laporanDAO.findAllPenemuan();
        return layananPencocokan.cariPotensiKecocokanDenganSkor(laporanHilang, daftarPenemuan);
    }

    public KlaimBarang prosesPengajuanKlaim(Pengguna penggunaAktif, String idLaporanPenemuan, String deskripsiBukti)
            throws AksesDitolakException, DataTidakDitemukanException, ValidasiInputException, KlaimTidakValidException {
        if (!(penggunaAktif instanceof CivitasAkademika civitas)) {
            throw new AksesDitolakException("Hanya Civitas Akademika yang dapat mengajukan klaim kepemilikan barang.");
        }
        LaporanBarang laporan = getLaporanById(idLaporanPenemuan);
        if (!(laporan instanceof LaporanPenemuan laporanPenemuan)) {
            throw new KlaimTidakValidException("Klaim kepemilikan hanya dapat diajukan pada Laporan Penemuan.");
        }
        if (klaimDAO.existsActiveClaimByUser(civitas.getIdPengguna(), idLaporanPenemuan)) {
            throw new KlaimTidakValidException("Anda sudah memiliki pengajuan klaim yang sedang menunggu verifikasi pada barang ini.");
        }

        // Memanggil method domain OOP CivitasAkademika.ajukanKlaim()
        KlaimBarang klaimBaru = civitas.ajukanKlaim(laporanPenemuan, deskripsiBukti);
        klaimDAO.simpanKlaimBaruTransaksional(klaimBaru);

        sinkronkanCatatanAktivitas();
        pencatatAktivitas.catatAktivitas(
                civitas,
                "Mengajukan klaim kepemilikan " + klaimBaru.getIdKlaim(),
                laporanPenemuan.getIdLaporan());
        return klaimBaru;
    }

    public void prosesVerifikasiKlaim(Pengguna penggunaAktif, String idKlaim, boolean disetujui)
            throws AksesDitolakException, DataTidakDitemukanException, KlaimTidakValidException {
        if (!(penggunaAktif instanceof Petugas petugas)) {
            throw new AksesDitolakException("Akses ditolak: Hanya Petugas Kampus yang berwenang memverifikasi klaim.");
        }
        KlaimBarang klaim = klaimDAO.findById(idKlaim)
                .orElseThrow(() -> new DataTidakDitemukanException("Data klaim '" + idKlaim + "' tidak ditemukan."));

        sinkronkanCatatanAktivitas();
        // Memanggil method domain OOP Petugas.verifikasiKlaim() -> memicu PencatatAktivitas.catatAktivitas()
        petugas.verifikasiKlaim(klaim, disetujui, pencatatAktivitas);
        klaimDAO.simpanKeputusanVerifikasiTransaksional(klaim);
    }

    public void verifikasiPenitipanBarangOlehPetugas(Pengguna penggunaAktif, String idLaporan)
            throws AksesDitolakException, DataTidakDitemukanException {
        if (!(penggunaAktif instanceof Petugas petugas)) {
            throw new AksesDitolakException("Hanya Petugas yang dapat memverifikasi penitipan fisik barang.");
        }
        LaporanBarang laporan = getLaporanById(idLaporan);
        if (laporan.getStatus() == StatusLaporan.TERBUKA) {
            laporan.perbaruiStatus(StatusLaporan.TERVERIFIKASI);
            laporanDAO.updateStatus(idLaporan, StatusLaporan.TERVERIFIKASI);
            sinkronkanCatatanAktivitas();
            pencatatAktivitas.catatAktivitas(
                    petugas,
                    "Memverifikasi penerimaan fisik barang di pos keamanan",
                    idLaporan);
        }
    }

    public void hapusLaporan(Pengguna penggunaAktif, String idLaporan)
            throws AksesDitolakException, DataTidakDitemukanException {
        if (penggunaAktif == null) {
            throw new AksesDitolakException("Silakan masuk terlebih dahulu untuk menghapus laporan.");
        }
        LaporanBarang laporan = getLaporanById(idLaporan);
        boolean adalahPetugas = penggunaAktif instanceof Petugas;
        boolean adalahPemilik = laporan.getPelapor() != null
                && penggunaAktif.getIdPengguna().equals(laporan.getPelapor().getIdPengguna());

        if (!adalahPetugas) {
            if (!adalahPemilik) {
                throw new AksesDitolakException("Anda hanya dapat menghapus laporan yang Anda buat sendiri.");
            }
            if (laporan.getStatus() != StatusLaporan.TERBUKA) {
                throw new AksesDitolakException("Laporan yang sudah diverifikasi, diklaim, atau selesai hanya dapat dihapus oleh Petugas.");
            }
        }

        laporanDAO.deleteByIdTransaksional(idLaporan);
        sinkronkanCatatanAktivitas();
        pencatatAktivitas.catatAktivitas(
                penggunaAktif,
                "Menghapus laporan " + laporan.getNamaBarang(),
                idLaporan);
    }

    public LayananStatistik muatLayananStatistikTerbaru() {
        List<LaporanBarang> semuaLaporan = laporanDAO.findAll();
        layananStatistik.setDaftarLaporan(semuaLaporan);
        return layananStatistik;
    }

    public List<KlaimBarang> getSemuaKlaim() {
        return klaimDAO.findAll();
    }

    public List<KlaimBarang> getKlaimByLaporan(String idLaporan) {
        return klaimDAO.findByLaporanId(idLaporan);
    }

    public List<CatatanAktivitas> getCatatanByLaporan(String idLaporan) {
        sinkronkanCatatanAktivitas();
        return pencatatAktivitas.getCatatanByLaporan(idLaporan);
    }

    public List<CatatanAktivitas> getSemuaCatatanAktivitas() {
        sinkronkanCatatanAktivitas();
        return pencatatAktivitas.getDaftarCatatan();
    }

    private void sinkronkanCatatanAktivitas() {
        pencatatAktivitas.setDaftarCatatan(catatanDAO.findAll());
    }
}
