package com.findit.findit.dao;

import com.findit.findit.exception.DatabaseJdbcException;
import com.findit.findit.model.LaporanBarang;
import com.findit.findit.model.LaporanKehilangan;
import com.findit.findit.model.LaporanPenemuan;
import com.findit.findit.model.Pengguna;
import com.findit.findit.model.StatusLaporan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class LaporanJdbcDAO {
    private final JdbcConnectionManager connectionManager;

    private static final String BASE_SELECT = """
            SELECT l.id_laporan, l.jenis_laporan, l.nama_barang, l.kategori, l.lokasi,
                   l.deskripsi, l.tanggal, l.url_foto, l.status, l.imbalan, l.lokasi_penyimpanan,
                   p.id_pengguna AS p_id_pengguna, p.nama AS p_nama, p.email AS p_email,
                   p.kata_sandi AS p_kata_sandi, p.tipe_pengguna AS p_tipe_pengguna,
                   p.nomor_identitas AS p_nomor_identitas, p.kategori_pengguna AS p_kategori_pengguna,
                   p.unit_atau_prodi AS p_unit_atau_prodi, p.id_petugas AS p_id_petugas, p.unit_kerja AS p_unit_kerja
            FROM laporan_barang l
            JOIN pengguna p ON l.id_pelapor = p.id_pengguna
            """;

    public LaporanJdbcDAO(JdbcConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public List<LaporanBarang> findAll() {
        String sql = BASE_SELECT + " ORDER BY l.tanggal DESC";
        List<LaporanBarang> hasil = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRowToLaporan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil daftar laporan barang via JDBC: " + e.getMessage(), e);
        }
    }

    public List<LaporanPenemuan> findAllPenemuan() {
        String sql = BASE_SELECT + " WHERE l.jenis_laporan = 'PENEMUAN' ORDER BY l.tanggal DESC";
        List<LaporanPenemuan> hasil = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LaporanBarang item = mapRowToLaporan(rs);
                if (item instanceof LaporanPenemuan penemuan) {
                    hasil.add(penemuan);
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil daftar laporan penemuan: " + e.getMessage(), e);
        }
    }

    public List<LaporanKehilangan> findAllKehilangan() {
        String sql = BASE_SELECT + " WHERE l.jenis_laporan = 'KEHILANGAN' ORDER BY l.tanggal DESC";
        List<LaporanKehilangan> hasil = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LaporanBarang item = mapRowToLaporan(rs);
                if (item instanceof LaporanKehilangan kehilangan) {
                    hasil.add(kehilangan);
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil daftar laporan kehilangan: " + e.getMessage(), e);
        }
    }

    public Optional<LaporanBarang> findById(String idLaporan) {
        String sql = BASE_SELECT + " WHERE l.id_laporan = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLaporan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToLaporan(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mencari laporan berdasarkan ID: " + e.getMessage(), e);
        }
    }

    public void insert(LaporanBarang laporan) {
        String sql = """
                INSERT INTO laporan_barang (id_laporan, jenis_laporan, nama_barang, kategori, lokasi,
                                            deskripsi, tanggal, url_foto, status, id_pelapor,
                                            imbalan, lokasi_penyimpanan)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, laporan.getIdLaporan());
            ps.setString(2, laporan.getJenisLaporan());
            ps.setString(3, laporan.getNamaBarang());
            ps.setString(4, laporan.getKategori());
            ps.setString(5, laporan.getLokasi());
            ps.setString(6, laporan.getDeskripsi());
            LocalDateTime tgl = laporan.getTanggal() != null ? laporan.getTanggal() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(tgl));
            ps.setString(8, laporan.getUrlFoto());
            ps.setString(9, laporan.getStatus().name());
            ps.setString(10, laporan.getPelapor().getIdPengguna());

            if (laporan instanceof LaporanKehilangan hilang) {
                ps.setString(11, hilang.getImbalan());
                ps.setString(12, null);
            } else if (laporan instanceof LaporanPenemuan temu) {
                ps.setString(11, null);
                ps.setString(12, temu.getLokasiPenyimpanan());
            } else {
                ps.setString(11, null);
                ps.setString(12, null);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal menyimpan laporan baru ke PostgreSQL: " + e.getMessage(), e);
        }
    }

    public void updateStatus(String idLaporan, StatusLaporan statusBaru) {
        String sql = "UPDATE laporan_barang SET status = ? WHERE id_laporan = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru.name());
            ps.setString(2, idLaporan);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal memperbarui status laporan: " + e.getMessage(), e);
        }
    }

    public void deleteByIdTransaksional(String idLaporan) {
        String deleteKlaimSql = "DELETE FROM klaim_barang WHERE id_laporan = ?";
        String deleteLaporanSql = "DELETE FROM laporan_barang WHERE id_laporan = ?";
        try (Connection conn = connectionManager.getConnection()) {
            boolean prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement psKlaim = conn.prepareStatement(deleteKlaimSql);
                 PreparedStatement psLaporan = conn.prepareStatement(deleteLaporanSql)) {
                psKlaim.setString(1, idLaporan);
                psKlaim.executeUpdate();

                psLaporan.setString(1, idLaporan);
                psLaporan.executeUpdate();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prevAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal menghapus laporan dari database: " + e.getMessage(), e);
        }
    }

    public static LaporanBarang mapRowToLaporan(ResultSet rs) throws SQLException {
        Pengguna pelapor = PenggunaJdbcDAO.mapRowToPenggunaWithPrefix(rs, "p_");
        String jenis = rs.getString("jenis_laporan");
        String id = rs.getString("id_laporan");
        String nama = rs.getString("nama_barang");
        String kategori = rs.getString("kategori");
        String lokasi = rs.getString("lokasi");
        String deskripsi = rs.getString("deskripsi");
        Timestamp ts = rs.getTimestamp("tanggal");
        LocalDateTime tanggal = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        String urlFoto = rs.getString("url_foto");
        StatusLaporan status = StatusLaporan.valueOf(rs.getString("status"));

        if ("KEHILANGAN".equalsIgnoreCase(jenis)) {
            return new LaporanKehilangan(
                    id, nama, kategori, lokasi, deskripsi, tanggal, urlFoto, status, pelapor,
                    rs.getString("imbalan"));
        }
        return new LaporanPenemuan(
                id, nama, kategori, lokasi, deskripsi, tanggal, urlFoto, status, pelapor,
                rs.getString("lokasi_penyimpanan"));
    }
}
