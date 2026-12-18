CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna VARCHAR(32) PRIMARY KEY,
    nama VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    kata_sandi VARCHAR(255) NOT NULL,
    tipe_pengguna VARCHAR(24) NOT NULL CHECK (tipe_pengguna IN ('CIVITAS', 'PETUGAS')),
    nomor_identitas VARCHAR(40),
    kategori_pengguna VARCHAR(40),
    unit_atau_prodi VARCHAR(120),
    id_petugas VARCHAR(40),
    unit_kerja VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS laporan_barang (
    id_laporan VARCHAR(32) PRIMARY KEY,
    jenis_laporan VARCHAR(20) NOT NULL CHECK (jenis_laporan IN ('KEHILANGAN', 'PENEMUAN')),
    nama_barang VARCHAR(150) NOT NULL,
    kategori VARCHAR(60) NOT NULL,
    lokasi VARCHAR(150) NOT NULL,
    deskripsi TEXT NOT NULL,
    tanggal TIMESTAMP NOT NULL,
    url_foto VARCHAR(500),
    status VARCHAR(24) NOT NULL CHECK (status IN ('TERBUKA', 'TERVERIFIKASI', 'DIKLAIM', 'SELESAI')),
    id_pelapor VARCHAR(32) NOT NULL REFERENCES pengguna(id_pengguna),
    imbalan VARCHAR(150),
    lokasi_penyimpanan VARCHAR(150)
);

CREATE INDEX IF NOT EXISTS idx_laporan_pelapor ON laporan_barang(id_pelapor);
CREATE INDEX IF NOT EXISTS idx_laporan_jenis_status ON laporan_barang(jenis_laporan, status);
CREATE INDEX IF NOT EXISTS idx_laporan_kategori ON laporan_barang(kategori);

CREATE TABLE IF NOT EXISTS klaim_barang (
    id_klaim VARCHAR(32) PRIMARY KEY,
    id_pengklaim VARCHAR(32) NOT NULL REFERENCES pengguna(id_pengguna),
    id_laporan VARCHAR(32) NOT NULL REFERENCES laporan_barang(id_laporan),
    deskripsi_bukti TEXT NOT NULL,
    status VARCHAR(24) NOT NULL CHECK (status IN ('MENUNGGU', 'DISETUJUI', 'DITOLAK'))
);

CREATE INDEX IF NOT EXISTS idx_klaim_pengklaim ON klaim_barang(id_pengklaim);
CREATE INDEX IF NOT EXISTS idx_klaim_laporan ON klaim_barang(id_laporan);
CREATE INDEX IF NOT EXISTS idx_klaim_status ON klaim_barang(status);

CREATE TABLE IF NOT EXISTS catatan_aktivitas (
    id_catatan VARCHAR(32) PRIMARY KEY,
    waktu TIMESTAMP NOT NULL,
    aksi TEXT NOT NULL,
    id_laporan_target VARCHAR(32) NOT NULL,
    id_pelaku VARCHAR(32) NOT NULL REFERENCES pengguna(id_pengguna)
);

CREATE INDEX IF NOT EXISTS idx_catatan_laporan ON catatan_aktivitas(id_laporan_target);
CREATE INDEX IF NOT EXISTS idx_catatan_waktu ON catatan_aktivitas(waktu DESC);
