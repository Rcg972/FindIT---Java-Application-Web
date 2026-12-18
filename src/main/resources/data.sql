-- Data Awal Pengguna Kampus (Netral)
INSERT INTO pengguna (id_pengguna, nama, email, kata_sandi, tipe_pengguna, nomor_identitas, kategori_pengguna, unit_atau_prodi, id_petugas, unit_kerja)
VALUES
    ('USR-001', 'Muhammad Taufik', 'taufik@kampus.ac.id', 'password123', 'CIVITAS', '103062400085', 'Mahasiswa', 'S1 Teknologi Informasi', NULL, NULL),
    ('USR-002', 'Muhammad Fadhil Faruqi', 'fadhil@kampus.ac.id', 'password123', 'CIVITAS', '103062400066', 'Mahasiswa', 'S1 Teknologi Informasi', NULL, NULL),
    ('USR-003', 'Kevin Almast Theo', 'kevin@kampus.ac.id', 'password123', 'CIVITAS', '103062400099', 'Mahasiswa', 'S1 Teknologi Informasi', NULL, NULL),
    ('USR-004', 'Dani Alyansya', 'petugas@kampus.ac.id', 'password123', 'PETUGAS', NULL, NULL, NULL, 'PTG-001', 'Pos Keamanan Gedung Utama'),
    ('USR-005', 'Syauqi Hilyah Santoso', 'syauqi.petugas@kampus.ac.id', 'password123', 'PETUGAS', NULL, NULL, NULL, 'PTG-002', 'Pos Keamanan Perpustakaan Pusat')
ON CONFLICT (id_pengguna) DO NOTHING;

-- Data Awal Laporan Kehilangan & Penemuan (Tanpa gambar placeholder palsu)
INSERT INTO laporan_barang (id_laporan, jenis_laporan, nama_barang, kategori, lokasi, deskripsi, tanggal, url_foto, status, id_pelapor, imbalan, lokasi_penyimpanan)
VALUES
    ('LAP-101', 'KEHILANGAN', 'Dompet Kulit Hitam Berisi Kartu Mahasiswa', 'Dokumen & Identitas', 'Gedung Kuliah Utama Lantai 4', 'Dompet kulit hitam merek Braun Buffel berisi kartu tanda mahasiswa dan kartu identitas.', '2026-12-16 10:15:00', NULL, 'TERBUKA', 'USR-001', 'Rp 100.000', NULL),
    ('LAP-102', 'PENEMUAN', 'Dompet Hitam & Kartu Mahasiswa', 'Dokumen & Identitas', 'Gedung Kuliah Utama Ruang 404', 'Ditemukan dompet kulit hitam di kolong meja kelas 404 berisi kartu identitas mahasiswa.', '2026-12-16 13:30:00', NULL, 'TERVERIFIKASI', 'USR-002', NULL, 'Pos Keamanan Gedung Utama Lantai 1'),
    ('LAP-103', 'KEHILANGAN', 'Charger Laptop Asus Type-C 100W', 'Elektronik', 'Perpustakaan Pusat Lantai 2', 'Adaptor charger hitam 100W kabel braided dengan stiker kecil di sudut adaptor.', '2026-12-17 09:00:00', NULL, 'TERBUKA', 'USR-003', 'Rp 50.000', NULL),
    ('LAP-104', 'PENEMUAN', 'Adaptor Charger Laptop Asus Type-C', 'Elektronik', 'Perpustakaan Pusat Area Diskusi', 'Ditemukan charger laptop Asus hitam tertinggal di meja baca area diskusi perpustakaan.', '2026-12-17 14:20:00', NULL, 'TERBUKA', 'USR-002', NULL, 'Meja Layanan Resepsionis Perpustakaan'),
    ('LAP-105', 'PENEMUAN', 'Kunci Motor Honda Vario Gantungan Karet', 'Kunci & Aksesoris', 'Parkiran Motor Gedung Timur', 'Kunci kontak Honda dengan gantungan karet merah ditemukan di dekat pintu keluar parkiran.', '2026-12-15 16:45:00', NULL, 'DIKLAIM', 'USR-001', NULL, 'Pos Keamanan Gedung Utama Lantai 1'),
    ('LAP-106', 'PENEMUAN', 'Tumbler Biru Navy 16oz', 'Perlengkapan Pribadi', 'Kantin Pusat Kampus', 'Botol minum biru navy ukuran 16oz ditemukan tertinggal di meja kantin bagian tengah.', '2026-12-12 12:10:00', NULL, 'SELESAI', 'USR-003', NULL, 'Pos Keamanan Perpustakaan Pusat')
ON CONFLICT (id_laporan) DO NOTHING;

-- Data Awal Klaim Barang
INSERT INTO klaim_barang (id_klaim, id_pengklaim, id_laporan, deskripsi_bukti, status)
VALUES
    ('KLM-201', 'USR-003', 'LAP-105', 'Kunci motor Vario 160 milik saya, di balik gantungan karet merah ada goresan inisial KAT dan stiker nomor plat D 4512 ZTR.', 'MENUNGGU'),
    ('KLM-200', 'USR-002', 'LAP-106', 'Di bagian bawah tumbler ada stiker nama Fadhil dan sedikit penyok kecil di tutup botol.', 'DISETUJUI')
ON CONFLICT (id_klaim) DO NOTHING;

-- Data Awal Catatan Aktivitas
INSERT INTO catatan_aktivitas (id_catatan, waktu, aksi, id_laporan_target, id_pelaku)
VALUES
    ('LOG-301', '2026-12-12 15:00:00', 'Menyetujui klaim KLM-200 oleh Muhammad Fadhil Faruqi', 'LAP-106', 'USR-005'),
    ('LOG-302', '2026-12-16 14:00:00', 'Memverifikasi penitipan fisik barang temuan di Pos Keamanan Gedung Utama', 'LAP-102', 'USR-004'),
    ('LOG-303', '2026-12-16 17:10:00', 'Mengajukan klaim kepemilikan KLM-201 beserta bukti ciri khusus', 'LAP-105', 'USR-003')
ON CONFLICT (id_catatan) DO NOTHING;
