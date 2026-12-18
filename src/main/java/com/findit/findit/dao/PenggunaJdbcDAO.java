package com.findit.findit.dao;

import com.findit.findit.exception.DatabaseJdbcException;
import com.findit.findit.model.CivitasAkademika;
import com.findit.findit.model.Pengguna;
import com.findit.findit.model.Petugas;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PenggunaJdbcDAO {
    private final JdbcConnectionManager connectionManager;

    public PenggunaJdbcDAO(JdbcConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public Optional<Pengguna> findByEmail(String email) {
        String sql = "SELECT * FROM pengguna WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToPengguna(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil data pengguna berdasarkan email: " + e.getMessage(), e);
        }
    }

    public Optional<Pengguna> findById(String idPengguna) {
        String sql = "SELECT * FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToPengguna(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal mengambil data pengguna berdasarkan ID: " + e.getMessage(), e);
        }
    }

    public List<Pengguna> findAll() {
        String sql = "SELECT * FROM pengguna ORDER BY id_pengguna ASC";
        List<Pengguna> daftar = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRowToPengguna(rs));
            }
            return daftar;
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal memuat daftar pengguna: " + e.getMessage(), e);
        }
    }

    public void insertCivitas(CivitasAkademika civitas) {
        String sql = """
                INSERT INTO pengguna (id_pengguna, nama, email, kata_sandi, tipe_pengguna,
                                      nomor_identitas, kategori_pengguna, unit_atau_prodi)
                VALUES (?, ?, ?, ?, 'CIVITAS', ?, ?, ?)
                """;
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, civitas.getIdPengguna());
            ps.setString(2, civitas.getNama());
            ps.setString(3, civitas.getEmail());
            ps.setString(4, civitas.getKataSandi());
            ps.setString(5, civitas.getNomorIdentitas());
            ps.setString(6, civitas.getKategoriPengguna());
            ps.setString(7, civitas.getUnitAtauProdi());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseJdbcException("Gagal menyimpan pengguna baru ke database: " + e.getMessage(), e);
        }
    }

    public static Pengguna mapRowToPengguna(ResultSet rs) throws SQLException {
        return mapRowToPenggunaWithPrefix(rs, "");
    }

    public static Pengguna mapRowToPenggunaWithPrefix(ResultSet rs, String prefix) throws SQLException {
        String tipe = rs.getString(prefix + "tipe_pengguna");
        String id = rs.getString(prefix + "id_pengguna");
        String nama = rs.getString(prefix + "nama");
        String email = rs.getString(prefix + "email");
        String sandi = rs.getString(prefix + "kata_sandi");

        if ("PETUGAS".equalsIgnoreCase(tipe)) {
            return new Petugas(
                    id, nama, email, sandi,
                    rs.getString(prefix + "id_petugas"),
                    rs.getString(prefix + "unit_kerja"));
        }
        return new CivitasAkademika(
                id, nama, email, sandi,
                rs.getString(prefix + "nomor_identitas"),
                rs.getString(prefix + "kategori_pengguna"),
                rs.getString(prefix + "unit_atau_prodi"));
    }
}
