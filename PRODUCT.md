# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Civitas Akademika (Mahasiswa, Dosen, Staf):** Melaporkan barang hilang atau barang temuan di lingkungan kampus, mencari laporan berdasarkan kata kunci/kategori/lokasi, memeriksa rekomendasi kecocokan otomatis, serta mengajukan klaim kepemilikan dengan bukti ciri khusus.
- **Petugas Kampus (Satpam / Pengelola Pos Penyimpanan):** Memverifikasi penerimaan fisik barang temuan di pos keamanan, meninjau bukti kepemilikan pada pengajuan klaim untuk menyetujui atau menolak penyerahan barang, serta memantau riwayat aktivitas dan statistik pengembalian.

## Product Purpose

FindIT adalah platform web Lost & Found kampus terpusat yang menggantikan pengumuman tersebar di grup pesan instan dan pencatatan manual di pos keamanan. Keberhasilan diukur dari kecepatan menemukan pasangan laporan hilang-temuan serta keamanan serah-terima barang kepada pemilik sah melalui verifikasi berbukti dan jejak audit yang transparan.

## Positioning

Menggabungkan katalog pelaporan barang hilang dan temuan dalam satu registri terstruktur dengan pencocokan skor kemiripan multi-kriteria otomatis (*Smart Match*) serta alur klaim terverifikasi petugas yang tercatat kronologis.

## Operating Context

Digunakan di lingkungan perguruan tinggi umum pada layar desktop maupun ponsel ketika civitas baru menyadari barang tertinggal di ruang kelas/perpustakaan/kantin, atau oleh petugas pos keamanan gedung saat menerima titipan barang temuan dan melayani pengambilan barang. Evaluasi proyek juga mencakup pemeriksaan struktur MVC, OOP, Collection, Exception, dan JDBC oleh asisten praktikum pada kode sumber Java (bukan diekspos sebagai teks nama fungsi/kode di antarmuka pengguna).

## Capabilities and Constraints

- **Stack Terikat Proposal:** Java, Spring Boot MVC, Thymeleaf (Server-Side Rendering), HTML5, CSS3, Bootstrap 5.3, dan PostgreSQL (JDBC).
- **8 Kapabilitas Inti:** Pelaporan kehilangan & penemuan, pencarian terpadu, rekomendasi pencocokan otomatis (*Smart Match*), pengajuan klaim berbukti, autentikasi & pemisahan peran (`Civitas Akademika` vs `Petugas`), verifikasi klaim & manajemen status, riwayat catatan aktivitas, serta dasbor statistik.
- **Aturan Antarmuka Terkonfirmasi:**
  - Halaman Login tampil murni sebagai form autentikasi produksi (email & kata sandi) tanpa daftar tombol akun demo/debug.
  - Laporan tanpa foto asli menggunakan penanda badge/ikon kategori ringkas tanpa kotak gambar *placeholder* besar (`placehold.co`).
  - Identitas produk bersifat netral sebagai platform *Lost & Found* kampus umum (tidak terikat atribut satu universitas tertentu).
  - Tidak boleh ada kebocoran nama fungsi, kelas, tipe data, atau exception Java (`verifikasiKlaim()`, `Map<String, Integer>`, `[ValidasiInputException]`, dll.) pada teks antarmuka pengguna.

## Brand Commitments

- Nama produk: **FindIT** (*Sistem Lost & Found Kampus*).
- Bahasa antarmuka: Bahasa Indonesia yang lugas, jelas, dan operasional tanpa jargon internal kode.

## Evidence on Hand

- Basis data contoh (`src/main/resources/data.sql`) berisi skenario laporan kehilangan, penemuan, pengajuan klaim, dan log aktivitas kampus. Data sampel perlu dijaga netralitas lokasinya dan bebas dari URL *banner* teks `placehold.co` palsu.

## Product Principles

1. **Kejelasan Operasional di Atas Dekorasi:** Pengguna yang sedang panik kehilangan barang atau petugas pos yang sedang bertugas harus langsung melihat status, lokasi simpan, dan tindakan berikutnya dalam satu pandang.
2. **Bahasa Manusia, Bukan Bahasa Kode:** Antarmuka berbicara dalam istilah layanan kampus (*Menunggu Verifikasi*, *Pos Keamanan Gedung*, *Bukti Kepemilikan*), tidak pernah mengekspos nama method atau struktur data backend.
3. **Kepadatan Informasi yang Terpindai Cepat:** Gunakan indikator kategori dan status yang ringkas serta konsisten ketimbang kartu bergambar *placeholder* besar yang membuang ruang layar.
4. **Kepercayaan Melalui Transparansi Status:** Setiap perpindahan status laporan dan keputusan klaim memiliki alasan dan jejak waktu yang jelas.
