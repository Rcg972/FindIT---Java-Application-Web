package com.findit.findit.dao;

import com.findit.findit.exception.DatabaseJdbcException;
import com.findit.findit.model.CatatanAktivitas;
import com.findit.findit.model.Pengguna;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class CatatanAktivitasJdbcDAO {
    private final JdbcConnectionManager connectionManager;

    private static final String BASE_SELECT = """
            SELECT c.id_catatan, c.waktu, c.aksi, c.id_laporan_target,
                   p.id_pengguna AS p_id_pengguna, p.nama AS p_nama, p.email AS p_email,
                   p.kata_sandi AS p_kata_sandi, p.tipe_pengguna AS p_tipe_pengguna,
                   p.nomor_identitas AS p_nomor_identitas, p.kategori_pengguna AS p_kategori_pengguna,
                   p.unit_atau_prodi AS p_unit_atau_prodi, p.id_petugas AS p_id_petugas, p.unit_kerja AS p_unit_kerja
            FROM catatan_aktivitas c
            JOIN pengguna p ON c.id_pelaku = p.id_pengguna
            """;

    public CatatanAktivitasJdbcDAO(JdbcConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public List<CatatanAktivitas> findAll() {
        String sql = BASE_SELECT + " ORDER BY c.waktu DESC";
        List<CatatanAktivitas> daftar = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil catatan aktivitas: " + e.getMessage(), e);
        }
    }

    public void insert(CatatanAktivitas catatan) {
        String sql = """
                INSERT INTO catatan_aktivitas (id_catatan, waktu, aksi, id_laporan_target, id_pelaku)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, catatan.getIdCatatan());
            LocalDateTime w = catatan.getWaktu() != null ? catatan.getWaktu() : LocalDateTime.now();
            ps.setTimestamp(2, Timestamp.valueOf(w));
            ps.setString(3, catatan.getAksi());
            ps.setString(4, catatan.getIdLaporanTarget());
            ps.setString(5, catatan.getPelaku().getIdPengguna());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal menyimpan catatan aktivitas ke database: " + e.getMessage(), e);
        }
    }

    private CatatanAktivitas mapRow(ResultSet rs) throws SQLException {
        Pengguna pelaku = PenggunaJdbcDAO.mapRowToPenggunaWithPrefix(rs, "p_");
        Timestamp ts = rs.getTimestamp("waktu");
        LocalDateTime waktu = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new CatatanAktivitas(
                rs.getString("id_catatan"),
                waktu,
                rs.getString("aksi"),
                rs.getString("id_laporan_target"),
                pelaku);
    }
}
