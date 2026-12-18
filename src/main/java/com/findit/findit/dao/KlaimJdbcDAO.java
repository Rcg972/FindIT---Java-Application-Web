package com.findit.findit.dao;

import com.findit.findit.exception.DatabaseJdbcException;
import com.findit.findit.model.CivitasAkademika;
import com.findit.findit.model.KlaimBarang;
import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.Pengguna;
import com.findit.findit.model.StatusKlaim;
import com.findit.findit.model.StatusLaporan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class KlaimJdbcDAO {
    private final JdbcConnectionManager connectionManager;
    private final LaporanJdbcDAO laporanDAO;
    private final PenggunaJdbcDAO penggunaDAO;

    public KlaimJdbcDAO(
            JdbcConnectionManager connectionManager,
            LaporanJdbcDAO laporanDAO,
            PenggunaJdbcDAO penggunaDAO) {
        this.connectionManager = connectionManager;
        this.laporanDAO = laporanDAO;
        this.penggunaDAO = penggunaDAO;
    }

    public List<KlaimBarang> findAll() {
        String sql = "SELECT * FROM klaim_barang ORDER BY CASE status WHEN 'MENUNGGU' THEN 0 ELSE 1 END, id_klaim DESC";
        List<KlaimBarang> daftar = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapRowToKlaim(rs).ifPresent(daftar::add);
            }
            return daftar;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil daftar klaim barang: " + e.getMessage(), e);
        }
    }

    public List<KlaimBarang> findByLaporanId(String idLaporan) {
        String sql = "SELECT * FROM klaim_barang WHERE id_laporan = ? ORDER BY id_klaim DESC";
        List<KlaimBarang> daftar = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLaporan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapRowToKlaim(rs).ifPresent(daftar::add);
                }
            }
            return daftar;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mencari klaim untuk laporan: " + e.getMessage(), e);
        }
    }

    public Optional<KlaimBarang> findById(String idKlaim) {
        String sql = "SELECT * FROM klaim_barang WHERE id_klaim = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKlaim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToKlaim(rs);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil detail klaim: " + e.getMessage(), e);
        }
    }

    public boolean existsActiveClaimByUser(String idPengklaim, String idLaporan) {
        String sql = "SELECT 1 FROM klaim_barang WHERE id_pengklaim = ? AND id_laporan = ? AND status = 'MENUNGGU'";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengklaim);
            ps.setString(2, idLaporan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal memeriksa duplikasi klaim: " + e.getMessage(), e);
        }
    }

    public void simpanKlaimBaruTransaksional(KlaimBarang klaim) {
        String insertSql = """
                INSERT INTO klaim_barang (id_klaim, id_pengklaim, id_laporan, deskripsi_bukti, status)
                VALUES (?, ?, ?, ?, ?)
                """;
        String updateLaporanSql = """
                UPDATE laporan_barang SET status = 'DIKLAIM'
                WHERE id_laporan = ? AND status IN ('TERBUKA', 'TERVERIFIKASI')
                """;
        try (Connection conn = connectionManager.getConnection()) {
            boolean prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql);
                 PreparedStatement psUpdate = conn.prepareStatement(updateLaporanSql)) {
                psInsert.setString(1, klaim.getIdKlaim());
                psInsert.setString(2, klaim.getPengklaim().getIdPengguna());
                psInsert.setString(3, klaim.getLaporan().getIdLaporan());
                psInsert.setString(4, klaim.getDeskripsiBukti());
                psInsert.setString(5, klaim.getStatus().name());
                psInsert.executeUpdate();

                psUpdate.setString(1, klaim.getLaporan().getIdLaporan());
                psUpdate.executeUpdate();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prevAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Transaksi JDBC pengajuan klaim gagal: " + e.getMessage(), e);
        }
    }

    public void simpanKeputusanVerifikasiTransaksional(KlaimBarang klaim) {
        String updateKlaimSql = "UPDATE klaim_barang SET status = ? WHERE id_klaim = ?";
        String rejectOtherClaimsSql = """
                UPDATE klaim_barang SET status = 'DITOLAK'
                WHERE id_laporan = ? AND id_klaim <> ? AND status = 'MENUNGGU'
                """;
        String countRemainingPendingSql = """
                SELECT COUNT(*) FROM klaim_barang WHERE id_laporan = ? AND status = 'MENUNGGU'
                """;
        String updateLaporanSql = "UPDATE laporan_barang SET status = ? WHERE id_laporan = ?";

        try (Connection conn = connectionManager.getConnection()) {
            boolean prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement psKlaim = conn.prepareStatement(updateKlaimSql)) {
                psKlaim.setString(1, klaim.getStatus().name());
                psKlaim.setString(2, klaim.getIdKlaim());
                psKlaim.executeUpdate();

                String idLaporan = klaim.getLaporan().getIdLaporan();
                if (klaim.getStatus() == StatusKlaim.DISETUJUI) {
                    try (PreparedStatement psReject = conn.prepareStatement(rejectOtherClaimsSql);
                         PreparedStatement psLap = conn.prepareStatement(updateLaporanSql)) {
                        psReject.setString(1, idLaporan);
                        psReject.setString(2, klaim.getIdKlaim());
                        psReject.executeUpdate();

                        psLap.setString(1, StatusLaporan.SELESAI.name());
                        psLap.setString(2, idLaporan);
                        psLap.executeUpdate();
                    }
                } else if (klaim.getStatus() == StatusKlaim.DITOLAK) {
                    int sisaMenunggu = 0;
                    try (PreparedStatement psCount = conn.prepareStatement(countRemainingPendingSql)) {
                        psCount.setString(1, idLaporan);
                        try (ResultSet rs = psCount.executeQuery()) {
                            if (rs.next()) {
                                sisaMenunggu = rs.getInt(1);
                            }
                        }
                    }
                    if (sisaMenunggu == 0) {
                        try (PreparedStatement psLap = conn.prepareStatement(updateLaporanSql)) {
                            psLap.setString(1, StatusLaporan.TERVERIFIKASI.name());
                            psLap.setString(2, idLaporan);
                            psLap.executeUpdate();
                        }
                    }
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prevAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Transaksi JDBC verifikasi klaim gagal: " + e.getMessage(), e);
        }
    }

    private Optional<KlaimBarang> mapRowToKlaim(ResultSet rs) throws SQLException {
        String idKlaim = rs.getString("id_klaim");
        String idPengklaim = rs.getString("id_pengklaim");
        String idLaporan = rs.getString("id_laporan");
        String bukti = rs.getString("deskripsi_bukti");
        StatusKlaim status = StatusKlaim.valueOf(rs.getString("status"));

        Optional<Pengguna> optPengguna = penggunaDAO.findById(idPengklaim);
        Optional<LaporanBarang> optLaporan = laporanDAO.findById(idLaporan);
        if (optPengguna.isPresent()
                && optPengguna.get() instanceof CivitasAkademika civitas
                && optLaporan.isPresent()
                && optLaporan.get() instanceof LaporanPenemuan penemuan) {
            return Optional.of(new KlaimBarang(idKlaim, civitas, penemuan, bukti, status));
        }
        return Optional.empty();
    }
}
