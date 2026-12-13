-- ============================================================================
-- SKRIP BASIS DATA TAHAP 2 - GAME EDUKASI RAMBU-RAMBU LALU LINTAS
-- Mahasiswa : Muhamad Rizki Hidayat (NIM: 20250810017) - TINFC-2025-04
-- Mata Kuliah: Pemrograman Desktop (TINFCW242108) - Universitas Kuningan
-- ============================================================================

DROP DATABASE IF EXISTS game_rambu_lalu_lintas;
CREATE DATABASE game_rambu_lalu_lintas
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE game_rambu_lalu_lintas;

CREATE TABLE IF NOT EXISTS pengguna (
  id_pengguna  INT NOT NULL AUTO_INCREMENT,
  username     VARCHAR(30) NOT NULL,
  nama_lengkap VARCHAR(60) NOT NULL,
  kata_sandi   CHAR(64) NOT NULL,            -- hash SHA-256 dari garam + kata sandi
  garam        CHAR(32) NOT NULL,            -- salt acak per pengguna
  peran        ENUM('Staf IT','Pemain') NOT NULL,
  aktif        TINYINT(1) NOT NULL DEFAULT 1,
  dibuat_pada  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_pengguna),
  CONSTRAINT uq_pengguna_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pemain (
  id_pemain   INT NOT NULL AUTO_INCREMENT,
  id_pengguna INT NOT NULL,                  -- relasi 1 ke 1 dengan pengguna
  nis         VARCHAR(20) NULL,
  kelas       VARCHAR(10) NULL,              -- contoh: Umum
  PRIMARY KEY (id_pemain),
  CONSTRAINT uq_pemain_pengguna UNIQUE (id_pengguna),
  CONSTRAINT uq_pemain_nis UNIQUE (nis),
  CONSTRAINT fk_pemain_pengguna FOREIGN KEY (id_pengguna)
    REFERENCES pengguna (id_pengguna)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kategori_rambu (
  id_kategori   INT NOT NULL AUTO_INCREMENT,
  nama_kategori VARCHAR(30) NOT NULL,
  keterangan    VARCHAR(150) NULL,
  PRIMARY KEY (id_kategori),
  CONSTRAINT uq_kategori_nama UNIQUE (nama_kategori)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tingkat_kesulitan (
  id_tingkat    TINYINT NOT NULL,            -- 1 Mudah, 2 Sedang, 3 Sulit
  nama_tingkat  VARCHAR(20) NOT NULL,
  jumlah_soal   INT NOT NULL,
  batas_waktu   INT NOT NULL,                -- detik per soal
  jumlah_nyawa  INT NOT NULL,
  skor_per_soal INT NOT NULL,                -- skor maks per soal (100, dihitung berbasis waktu)
  PRIMARY KEY (id_tingkat),
  CONSTRAINT uq_tingkat_nama UNIQUE (nama_tingkat),
  CONSTRAINT ck_tingkat_id CHECK (id_tingkat BETWEEN 1 AND 3),
  CONSTRAINT ck_tingkat_nilai CHECK (jumlah_soal > 0 AND batas_waktu > 0
                                     AND jumlah_nyawa > 0 AND skor_per_soal > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rambu (
  id_rambu       INT NOT NULL AUTO_INCREMENT,
  nama_rambu     VARCHAR(80) NOT NULL,
  id_kategori    INT NOT NULL,
  id_tingkat     TINYINT NOT NULL,
  arti_rambu     VARCHAR(150) NOT NULL,      -- jawaban yang benar
  berkas_gambar  VARCHAR(150) NOT NULL,      -- path relatif berkas gambar
  penjelasan     VARCHAR(300) NOT NULL,
  aktif          TINYINT(1) NOT NULL DEFAULT 1,
  ditambahkan_oleh INT NOT NULL,
  dibuat_pada    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_rambu),
  CONSTRAINT uq_rambu_nama UNIQUE (nama_rambu),
  CONSTRAINT fk_rambu_kategori FOREIGN KEY (id_kategori)
    REFERENCES kategori_rambu (id_kategori)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_rambu_tingkat FOREIGN KEY (id_tingkat)
    REFERENCES tingkat_kesulitan (id_tingkat)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_rambu_pengguna FOREIGN KEY (ditambahkan_oleh)
    REFERENCES pengguna (id_pengguna)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pengecoh_rambu (
  id_pengecoh    INT NOT NULL AUTO_INCREMENT,
  id_rambu       INT NOT NULL,
  teks_pengecoh  VARCHAR(150) NOT NULL,      -- pilihan jawaban yang salah
  PRIMARY KEY (id_pengecoh),
  CONSTRAINT uq_pengecoh UNIQUE (id_rambu, teks_pengecoh),
  CONSTRAINT fk_pengecoh_rambu FOREIGN KEY (id_rambu)
    REFERENCES rambu (id_rambu)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sesi_permainan (
  id_sesi        INT NOT NULL AUTO_INCREMENT,
  id_pemain      INT NOT NULL,
  id_tingkat     TINYINT NOT NULL,
  waktu_mulai    DATETIME NOT NULL,
  waktu_selesai  DATETIME NOT NULL,
  skor           INT NOT NULL DEFAULT 0,
  jumlah_benar   INT NOT NULL DEFAULT 0,
  jumlah_salah   INT NOT NULL DEFAULT 0,     -- termasuk waktu habis
  nyawa_tersisa  INT NOT NULL DEFAULT 0,
  status         ENUM('Selesai','Kalah','Dihentikan') NOT NULL,
  PRIMARY KEY (id_sesi),
  CONSTRAINT fk_sesi_pemain FOREIGN KEY (id_pemain)
    REFERENCES pemain (id_pemain)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_sesi_tingkat FOREIGN KEY (id_tingkat)
    REFERENCES tingkat_kesulitan (id_tingkat)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT ck_sesi_nilai CHECK (skor >= 0 AND jumlah_benar >= 0
                                  AND jumlah_salah >= 0 AND nyawa_tersisa >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS jawaban_sesi (
  id_jawaban          INT NOT NULL AUTO_INCREMENT,
  id_sesi             INT NOT NULL,
  urutan              INT NOT NULL,
  id_rambu            INT NOT NULL,
  id_pengecoh_dipilih INT NULL,              -- terisi hanya bila status Salah
  status_jawaban      ENUM('Benar','Salah','Waktu Habis') NOT NULL,
  waktu_respons       DECIMAL(4,1) NOT NULL, -- detik
  PRIMARY KEY (id_jawaban),
  CONSTRAINT uq_jawaban_urutan UNIQUE (id_sesi, urutan),
  CONSTRAINT fk_jawaban_sesi FOREIGN KEY (id_sesi)
    REFERENCES sesi_permainan (id_sesi)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_jawaban_rambu FOREIGN KEY (id_rambu)
    REFERENCES rambu (id_rambu)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_jawaban_pengecoh FOREIGN KEY (id_pengecoh_dipilih)
    REFERENCES pengecoh_rambu (id_pengecoh)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;


-- ============================================================================
-- DATA MASTER AWAL (KATEGORI, TINGKAT KESULITAN, PENGGUNA, PEMAIN)
-- ============================================================================
INSERT INTO kategori_rambu (id_kategori, nama_kategori, keterangan) VALUES
  (1, 'Peringatan', 'Memberi peringatan adanya bahaya atau kondisi berbahaya di depan'),
  (2, 'Larangan',   'Menyatakan perbuatan yang dilarang dilakukan pengguna jalan'),
  (3, 'Perintah',   'Menyatakan perintah yang wajib dilakukan pengguna jalan'),
  (4, 'Petunjuk',   'Memberi petunjuk, informasi, atau fasilitas bagi pengguna jalan');

INSERT INTO tingkat_kesulitan (id_tingkat, nama_tingkat, jumlah_soal, batas_waktu, jumlah_nyawa, skor_per_soal) VALUES
  (1, 'Mudah',  10, 60, 3, 100),
  (2, 'Sedang', 15, 45, 3, 100),
  (3, 'Sulit',  20, 30, 3, 100);

-- Akun pengguna (semua kata sandi di-hash SHA-256 dengan garam acak 32 karakter)
-- Akun uji:
--   Staf IT : StafIT / admin123 (Muhamad Rizki Hidayat)
--   Pemain  : Lita / Lita123, Firda / Firda123, Sherin / Sherin123, Siti / Siti123, Ziyad / Ziyad123
INSERT INTO pengguna (id_pengguna, username, nama_lengkap, kata_sandi, garam, peran, aktif) VALUES
  (1, 'StafIT', 'Muhamad Rizki Hidayat',        SHA2(CONCAT('a1b2c3d4e5f60718293a4b5c6d7e8f90','admin123'),256),  'a1b2c3d4e5f60718293a4b5c6d7e8f90', 'Staf IT', 1),
  (2, 'Lita',   'Lita Widya Putri',             SHA2(CONCAT('11223344556677889900aabbccddeeff','Lita123'),256),   '11223344556677889900aabbccddeeff', 'Pemain',  1),
  (3, 'Firda',  'Finda Farhana',                SHA2(CONCAT('22334455667788990011bbccddeeffaa','Firda123'),256),  '22334455667788990011bbccddeeffaa', 'Pemain',  1),
  (4, 'Sherin', 'Sherin Tri Aprilia Pangesti',  SHA2(CONCAT('33445566778899001122ccddeeffaabb','Sherin123'),256), '33445566778899001122ccddeeffaabb', 'Pemain',  1),
  (5, 'Siti',   'Siti Puspita Indriyanti',      SHA2(CONCAT('44556677889900112233ddeeffaabbcc','Siti123'),256),   '44556677889900112233ddeeffaabbcc', 'Pemain',  1),
  (6, 'Ziyad',  'Ziyad Hakim Ayyasi',           SHA2(CONCAT('55667788990011223344eeffaabbccdd','Ziyad123'),256),  '55667788990011223344eeffaabbccdd', 'Pemain',  1);

INSERT INTO pemain (id_pemain, id_pengguna, nis, kelas) VALUES
  (1, 2, 'ID-001', 'Umum'),
  (2, 3, 'ID-002', 'Umum'),
  (3, 4, 'ID-003', 'Komunitas'),
  (4, 5, 'ID-004', 'Komunitas'),
  (5, 6, 'ID-005', 'Umum');

-- ============================================================================
-- DATA 45 RAMBU AKTIF (10 MUDAH, 15 SEDANG, 20 SULIT) + 135 PENGECOH
-- ============================================================================
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (1, 'Rambu Peringatan Hati-Hati', 1, 1, 'Peringatan adanya potensi bahaya di depan', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Rambu tanda seru memberi peringatan agar pengendara meningkatkan kewaspadaan terhadap bahaya di depan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (1, 'Dilarang masuk bagi semua kendaraan'), (1, 'Wajib berjalan lurus mengikuti lajur'), (1, 'Petunjuk tempat penyeberangan pejalan kaki');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (2, 'Rambu Larangan Masuk', 2, 1, 'Dilarang masuk bagi semua jenis kendaraan', 'gambar_rambu/rambu_larangan_masuk.png', 'Rambu lingkaran merah dengan garis putih melintang melarang semua kendaraan memasuki jalur tersebut.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (2, 'Peringatan permukaan jalan licin'), (2, 'Petunjuk fasilitas tempat parkir'), (2, 'Wajib mengikuti arah panah ke kiri');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (3, 'Rambu Larangan Stop', 2, 1, 'Kendaraan wajib berhenti sejenak untuk memastikan jalan aman', 'gambar_rambu/rambu_larangan_stop.png', 'Rambu segi delapan merah bertuliskan STOP mewajibkan pengendara berhenti sejenak sebelum melaju kembali.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (3, 'Dilarang parkir di sepanjang tepi jalan'), (3, 'Petunjuk menuju rumah sakit terdekat'), (3, 'Peringatan tikungan tajam ke kanan');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (4, 'Rambu Larangan Parkir', 2, 1, 'Dilarang memarkir kendaraan di area rambu', 'gambar_rambu/rambu_larangan_parkir.png', 'Huruf P yang dicoret miring merah menandakan kendaraan dilarang parkir, namun masih boleh berhenti sejenak.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (4, 'Dilarang berhenti dalam keadaan apa pun'), (4, 'Tempat parkir khusus sepeda motor'), (4, 'Peringatan area penyeberangan umum');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (5, 'Rambu Larangan Berhenti', 2, 1, 'Dilarang berhenti dan dilarang parkir di sepanjang area rambu', 'gambar_rambu/rambu_larangan_berhenti.png', 'Huruf S dengan tanda silang merah berarti kendaraan dilarang berhenti maupun parkir di titik tersebut.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (5, 'Kendaraan wajib berjalan pelan'), (5, 'Petunjuk lokasi pemberhentian bus'), (5, 'Dilarang mendahului kendaraan lain');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (6, 'Rambu Perintah Wajib Lurus', 3, 1, 'Pengendara wajib berjalan lurus mengikuti arah panah', 'gambar_rambu/rambu_perintah_lurus.png', 'Rambu lingkaran biru dengan panah putih ke atas memerintahkan kendaraan untuk tetap berjalan lurus.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (6, 'Dilarang berjalan lurus di persimpangan'), (6, 'Peringatan jalan menyempit di depan'), (6, 'Petunjuk jalan satu arah ke kanan');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (7, 'Rambu Petunjuk Zebra Cross', 4, 1, 'Petunjuk lokasi penyeberangan khusus pejalan kaki', 'gambar_rambu/rambu_petunjuk_zebra_cross.png', 'Rambu biru bergambar orang menyeberang menandakan lokasi zebra cross tempat pejalan kaki melintas.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (7, 'Larangan pejalan kaki melintas di jalan'), (7, 'Peringatan jalan berlubang di depan'), (7, 'Wajib berbelok ke kiri sebelum simpang');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (8, 'Rambu Petunjuk Rumah Sakit', 4, 1, 'Petunjuk lokasi fasilitas layanan kesehatan atau rumah sakit', 'gambar_rambu/rambu_petunjuk_rumah_sakit.png', 'Rambu persegi biru dengan lambang palang merah menunjukkan keberadaan rumah sakit terdekat.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (8, 'Larangan membunyikan klakson di pasar'), (8, 'Petunjuk lokasi tempat ibadah'), (8, 'Peringatan jembatan sempit di depan');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (9, 'Rambu Peringatan Jalan Licin', 1, 1, 'Peringatan permukaan jalan licin, kurangi kecepatan', 'gambar_rambu/rambu_peringatan_jalan_licin.png', 'Gambar mobil dengan jejak ban berliku memperingatkan jalan licin terutama saat hujan turun.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (9, 'Dilarang melintas bagi mobil penumpang'), (9, 'Petunjuk area cuci kendaraan bermotor'), (9, 'Wajib menyalakan lampu jarak jauh');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (10, 'Rambu Batas Kecepatan 40 km/jam', 2, 1, 'Kecepatan kendaraan dilarang melebihi 40 km per jam', 'gambar_rambu/rambu_larangan_kecepatan_40.png', 'Angka 40 di dalam lingkaran merah menetapkan batas kecepatan tertinggi 40 km/jam, umum di dekat kawasan padat pejalan kaki.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (10, 'Kecepatan minimal wajib 40 km per jam'), (10, 'Jarak menuju kota berikutnya 40 kilometer'), (10, 'Peringatan tanjakan sepanjang 40 meter');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (11, 'Rambu Peringatan Turunan Curam', 1, 2, 'Peringatan jalan menurun tajam, gunakan gigi rendah', 'gambar_rambu/rambu_peringatan_turunan_curam.png', 'Rambu kuning dengan bidang miring menurun mengingatkan pengendara untuk mengendalikan rem dan gigi rendah.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (11, 'Peringatan jalan menanjak terjal'), (11, 'Dilarang parkir di jalan menurun'), (11, 'Petunjuk menuju tempat wisata bukit');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (12, 'Rambu Peringatan Tikungan Tajam Kiri', 1, 2, 'Peringatan terdapat tikungan tajam ke arah kiri', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Memberi peringatan dini agar pengendara memperlambat laju menjelang tikungan tajam ke kiri.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (12, 'Wajib berbelok ke kiri di persimpangan'), (12, 'Dilarang berbelok ke arah kiri'), (12, 'Petunjuk jalan satu arah ke kiri');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (13, 'Rambu Peringatan Tikungan Tajam Kanan', 1, 2, 'Peringatan terdapat tikungan tajam ke arah kanan', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Memberi peringatan bahwa jalan di depan menikung tajam ke kanan sehingga perlu mengurangi kecepatan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (13, 'Wajib berbelok ke kanan segera'), (13, 'Dilarang berbelok ke arah kanan'), (13, 'Petunjuk jalur khusus kendaraan berat');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (14, 'Rambu Peringatan Kawasan Penyeberangan', 1, 2, 'Peringatan area kawasan ramai atau banyak pejalan kaki melintas', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Dipasang di sekitar kawasan fasilitas umum dan taman agar pengendara melambat dan waspada.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (14, 'Petunjuk lokasi taman kota'), (14, 'Larangan pejalan kaki melintasi trotoar'), (14, 'Wajib membunyikan klakson berkali-kali');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (15, 'Rambu Peringatan Persimpangan Empat', 1, 2, 'Peringatan akan memasuki persimpangan empat jalan', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Mengingatkan pengendara bahwa di depan terdapat perempatan sehingga harus waspada kendaraan dari arah lain.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (15, 'Petunjuk lokasi rumah sakit terdekat'), (15, 'Dilarang lurus pada persimpangan'), (15, 'Wajib memutar balik sebelum simpang');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (16, 'Rambu Peringatan Lampu Lalu Lintas', 1, 2, 'Peringatan di depan terdapat alat pemberi isyarat lalu lintas', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Pengendara diminta bersiap mematuhi lampu merah, kuning, dan hijau yang berada di depan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (16, 'Petunjuk lokasi bengkel resmi terdekat'), (16, 'Larangan berhenti saat lampu hijau'), (16, 'Wajib menyalakan lampu hazard');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (17, 'Rambu Larangan Belok Kiri', 2, 2, 'Kendaraan dilarang berbelok ke arah kiri', 'gambar_rambu/rambu_larangan_masuk.png', 'Tanda panah belok kiri yang dicoret merah melarang pengendara membelok ke kiri demi kelancaran lalu lintas.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (17, 'Peringatan tikungan tajam ke kiri'), (17, 'Wajib berbelok ke arah kiri'), (17, 'Petunjuk jalur khusus sepeda ke kiri');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (18, 'Rambu Larangan Belok Kanan', 2, 2, 'Kendaraan dilarang berbelok ke arah kanan', 'gambar_rambu/rambu_larangan_masuk.png', 'Melarang pengendara berbelok ke kanan karena dapat membahayakan arus kendaraan dari arah berlawanan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (18, 'Wajib berbelok ke arah kanan'), (18, 'Peringatan tikungan ganda ke kanan'), (18, 'Petunjuk jalan keluar menuju tol');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (19, 'Rambu Larangan Putar Balik', 2, 2, 'Kendaraan dilarang memutar balik arah di lokasi rambu', 'gambar_rambu/rambu_larangan_stop.png', 'Panah putar balik yang dicoret merah mencegah kemacetan dan tabrakan akibat manuver putar balik mendadak.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (19, 'Wajib memutar balik sebelum rambu'), (19, 'Peringatan jalan buntu di depan'), (19, 'Petunjuk area putar balik resmi');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (20, 'Rambu Larangan Mendahului', 2, 2, 'Dilarang mendahului kendaraan lain di sepanjang ruas jalan ini', 'gambar_rambu/rambu_larangan_kecepatan_40.png', 'Dipasang pada jalan sempit, tanjakan, atau tikungan untuk mencegah tabrakan dari arah berlawanan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (20, 'Wajib mendahului dari lajur kiri'), (20, 'Peringatan dua mobil berdampingan'), (20, 'Petunjuk jalur khusus mobil pribadi');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (21, 'Rambu Larangan Sepeda Motor', 2, 2, 'Sepeda motor dilarang melintas di jalur atau jalan ini', 'gambar_rambu/rambu_larangan_masuk.png', 'Melarang sepeda motor memasuki ruas jalan tertentu seperti jalan tol atau jalur khusus pejalan kaki.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (21, 'Jalur khusus bagi sepeda motor'), (21, 'Tempat parkir resmi sepeda motor'), (21, 'Peringatan banyak sepeda motor melintas');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (22, 'Rambu Perintah Wajib Belok Kiri', 3, 2, 'Pengendara wajib berbelok ke arah kiri mengikuti panah', 'gambar_rambu/rambu_perintah_lurus.png', 'Lingkaran biru dengan panah ke kiri mewajibkan semua kendaraan membelok ke kiri pada persimpangan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (22, 'Dilarang berbelok ke arah kiri'), (22, 'Peringatan jalan miring ke kiri'), (22, 'Petunjuk tempat istirahat di kiri');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (23, 'Rambu Perintah Wajib Belok Kanan', 3, 2, 'Pengendara wajib berbelok ke arah kanan mengikuti panah', 'gambar_rambu/rambu_perintah_lurus.png', 'Lingkaran biru dengan panah ke kanan mewajibkan kendaraan mengikuti arah belok kanan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (23, 'Dilarang berbelok ke arah kanan'), (23, 'Peringatan tikungan tajam ke kanan'), (23, 'Petunjuk arah menuju stasiun');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (24, 'Rambu Perintah Jalur Sepeda', 3, 2, 'Jalur wajib khusus bagi pengendara sepeda', 'gambar_rambu/rambu_perintah_lurus.png', 'Rambu biru bergambar sepeda menetapkan lajur tersebut khusus digunakan oleh pesepeda agar aman.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (24, 'Larangan sepeda melintas di jalan'), (24, 'Tempat penjualan dan servis sepeda'), (24, 'Peringatan banyak pesepeda menyeberang');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (25, 'Rambu Petunjuk Tempat Parkir', 4, 2, 'Petunjuk area yang diperbolehkan untuk memarkir kendaraan', 'gambar_rambu/rambu_petunjuk_zebra_cross.png', 'Rambu persegi biru bertuliskan huruf P putih menandakan lokasi parkir resmi bagi kendaraan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (25, 'Dilarang parkir di sepanjang jalan'), (25, 'Petunjuk pos polisi lalu lintas'), (25, 'Wajib berhenti untuk pemeriksaan');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (26, 'Rambu Peringatan Jalan Bergelombang', 1, 3, 'Peringatan permukaan jalan tidak rata atau bergelombang', 'gambar_rambu/rambu_peringatan_jalan_licin.png', 'Pengendara harus mengurangi kecepatan agar kendaraan tetap stabil saat melewati permukaan bergelombang.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (26, 'Peringatan jembatan angkat di depan'), (26, 'Petunjuk lokasi kolam renang umum'), (26, 'Dilarang melintas saat hujan deras');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (27, 'Rambu Peringatan Penyempitan Jalan', 1, 3, 'Peringatan badan jalan di depan menyempit dari kedua sisi', 'gambar_rambu/rambu_peringatan_turunan_curam.png', 'Mengingatkan pengendara untuk antre bergantian dan tidak saling mendahului di bagian jalan yang sempit.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (27, 'Petunjuk pelebaran lajur jalan tol'), (27, 'Wajib menggunakan lajur paling kanan'), (27, 'Larangan kendaraan roda empat masuk');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (28, 'Rambu Peringatan Tanjakan Terjal', 1, 3, 'Peringatan jalan menanjak curam, siapkan gigi rendah', 'gambar_rambu/rambu_peringatan_turunan_curam.png', 'Pengendara perlu menjaga jarak aman dan memakai gigi rendah agar kendaraan kuat menanjak.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (28, 'Peringatan jalan menurun tajam'), (28, 'Petunjuk area perkemahan pegunungan'), (28, 'Dilarang menggunakan gigi rendah');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (29, 'Rambu Peringatan Longsoran Batu', 1, 3, 'Peringatan daerah rawan longsor atau runtuhan batu dari tebing', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Pengendara diminta waspada terhadap potensi material batu jatuh di jalan perbukitan dan tidak berhenti lama.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (29, 'Petunjuk lokasi pertambangan batu'), (29, 'Larangan membuang sampah di tebing'), (29, 'Peringatan perbaikan permukaan aspal');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (30, 'Rambu Peringatan Perlintasan Kereta Berpalang', 1, 3, 'Peringatan di depan terdapat perlintasan kereta api berpintu', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Mengingatkan pengendara untuk bersiap berhenti saat palang pintu kereta api mulai diturunkan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (30, 'Petunjuk lokasi stasiun kereta api'), (30, 'Larangan berhenti di dekat jembatan'), (30, 'Wajib melaju cepat melewati rel');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (31, 'Rambu Peringatan Perlintasan Kereta Tanpa Palang', 1, 3, 'Peringatan perlintasan sebidang kereta api tanpa pintu palang', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Pengendara wajib berhenti, menengok kanan-kiri, dan memastikan tidak ada kereta api sebelum melintas.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (31, 'Petunjuk museum kereta api lokal'), (31, 'Larangan kereta api melintas malam'), (31, 'Wajib membunyikan klakson di rel');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (32, 'Rambu Peringatan Pekerjaan Jalan', 1, 3, 'Peringatan sedang ada pekerjaan perbaikan jalan di depan', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Pengendara diminta memperlambat laju dan mengikuti arahan petugas pengatur lalu lintas di area proyek.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (32, 'Petunjuk area pembuangan tanah proyek'), (32, 'Larangan pekerja melintas di jalan'), (32, 'Wajib parkir di pinggir area proyek');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (33, 'Rambu Peringatan Bundaran', 1, 3, 'Peringatan di depan terdapat persimpangan berbentuk bundaran', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Pengendara harus melambat dan mendahulukan kendaraan yang sudah melaju di dalam lingkaran bundaran.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (33, 'Wajib memutar balik sebelum simpang'), (33, 'Larangan melingkari taman kota'), (33, 'Petunjuk arah menuju pusat kota');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (34, 'Rambu Peringatan Lalu Lintas Dua Arah', 1, 3, 'Peringatan jalan di depan berubah menjadi lalu lintas dua arah', 'gambar_rambu/rambu_peringatan_hati_hati.png', 'Pengendara harus tetap berada di lajur kiri karena kendaraan dari arah berlawanan melintas di jalur yang sama.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (34, 'Petunjuk jalan satu arah ke depan'), (34, 'Wajib berpindah ke lajur paling kanan'), (34, 'Larangan mendahului di jalan tol');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (35, 'Rambu Larangan Bunyikan Klakson', 2, 3, 'Dilarang membunyikan isyarat suara atau klakson', 'gambar_rambu/rambu_larangan_berhenti.png', 'Umumnya dipasang di depan rumah sakit, perpustakaan, atau tempat ibadah untuk menjaga ketenangan lingkungan.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (35, 'Wajib membunyikan klakson di tikungan'), (35, 'Petunjuk lokasi toko peralatan musik'), (35, 'Peringatan kebisingan di kawasan pabrik');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (36, 'Rambu Larangan Pejalan Kaki', 2, 3, 'Pejalan kaki dilarang melintas di ruas jalan ini', 'gambar_rambu/rambu_larangan_masuk.png', 'Dipasang di jalan bebas hambatan atau terowongan berbahaya yang tidak memiliki trotoar bagi pejalan kaki.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (36, 'Petunjuk jalur khusus pejalan kaki'), (36, 'Peringatan banyak pejalan kaki melintas'), (36, 'Wajib menyeberang melalui zebra cross');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (37, 'Rambu Larangan Sepeda', 2, 3, 'Sepeda dilarang memasuki ruas jalan ini', 'gambar_rambu/rambu_larangan_parkir.png', 'Melarang pengendara sepeda melintas di jalur cepat demi keselamatan pesepeda.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (37, 'Wajib bersepeda di lajur kanan'), (37, 'Petunjuk tempat penyewaan sepeda'), (37, 'Peringatan banyak sepeda di depan');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (38, 'Rambu Larangan Kendaraan Berat / Truk', 2, 3, 'Mobil barang atau truk dilarang melintas di ruas jalan ini', 'gambar_rambu/rambu_larangan_stop.png', 'Diterapkan pada jalan pemukiman atau jembatan dengan daya dukung terbatas agar jalan tidak rusak.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (38, 'Jalur khusus kendaraan angkutan barang'), (38, 'Petunjuk terminal bongkar muat truk'), (38, 'Peringatan banyak truk keluar masuk');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (39, 'Rambu Larangan Tinggi Maksimal 3.5 Meter', 2, 3, 'Kendaraan dengan tinggi lebih dari 3,5 meter dilarang masuk', 'gambar_rambu/rambu_larangan_kecepatan_40.png', 'Dipasang sebelum terowongan, jembatan penyeberangan, atau portal agar kendaraan tinggi tidak tersangkut.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (39, 'Batas lebar jalan maksimal 3,5 meter'), (39, 'Jarak jembatan di depan 3,5 kilometer'), (39, 'Kecepatan minimal 35 km per jam');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (40, 'Rambu Perintah Wajib Mengikuti Bundaran', 3, 3, 'Kendaraan wajib berjalan searah jarum jam mengelilingi bundaran', 'gambar_rambu/rambu_perintah_lurus.png', 'Lingkaran biru dengan tiga panah melingkar mewajibkan kendaraan mengikuti arus resmi bundaran.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (40, 'Dilarang memutar di sekitar bundaran'), (40, 'Peringatan jalan licin di bundaran'), (40, 'Petunjuk area daur ulang sampah');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (41, 'Rambu Perintah Lajur Khusus Pejalan Kaki', 3, 3, 'Jalur wajib khusus bagi pejalan kaki (trotoar/pedestrian)', 'gambar_rambu/rambu_perintah_lurus.png', 'Menetapkan jalur yang hanya boleh digunakan pejalan kaki sehingga kendaraan bermotor dilarang masuk.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (41, 'Larangan pejalan kaki memasuki area'), (41, 'Petunjuk tempat penyeberangan bawah tanah'), (41, 'Peringatan kawasan taman rekreasi umum');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (42, 'Rambu Perintah Wajib Kecepatan Minimal 60', 3, 3, 'Kendaraan wajib melaju dengan kecepatan minimal 60 km per jam', 'gambar_rambu/rambu_perintah_lurus.png', 'Lingkaran biru bertuliskan angka 60 pada jalan tol mewajibkan kendaraan tidak melaju terlalu lambat.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (42, 'Kecepatan dilarang melebihi 60 km per jam'), (42, 'Jarak menuju pintu tol 60 kilometer'), (42, 'Peringatan batas muatan maksimal 60 ton');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (43, 'Rambu Petunjuk SPBU / Pom Bensin', 4, 3, 'Petunjuk lokasi Stasiun Pengisian Bahan Bakar Umum (SPBU)', 'gambar_rambu/rambu_petunjuk_rumah_sakit.png', 'Rambu biru bergambar pompa bahan bakar menginformasikan jarak atau lokasi SPBU terdekat.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (43, 'Larangan membawa bahan mudah terbakar'), (43, 'Petunjuk lokasi bengkel resmi mobil'), (43, 'Peringatan tumpahan minyak di jalan');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (44, 'Rambu Petunjuk Jalan Buntu', 4, 3, 'Petunjuk bahwa ruas jalan di depan buntu atau tidak tembus', 'gambar_rambu/rambu_petunjuk_zebra_cross.png', 'Rambu persegi biru bergaris huruf T dengan ujung merah memberi tahu kendaraan bahwa jalan tidak berlanjut.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (44, 'Wajib berhenti sebelum ujung jalan'), (44, 'Peringatan persimpangan tiga di depan'), (44, 'Larangan memutar balik di gang');
INSERT INTO rambu (id_rambu, nama_rambu, id_kategori, id_tingkat, arti_rambu, berkas_gambar, penjelasan, aktif, ditambahkan_oleh) VALUES (45, 'Rambu Petunjuk Masjid / Tempat Ibadah', 4, 3, 'Petunjuk lokasi tempat ibadah masjid di sekitar jalan', 'gambar_rambu/rambu_petunjuk_rumah_sakit.png', 'Rambu biru berlambang kubah masjid memudahkan pengguna jalan menemukan tempat ibadah terdekat.', 1, 1);
INSERT INTO pengecoh_rambu (id_rambu, teks_pengecoh) VALUES (45, 'Larangan parkir di depan gedung umum'), (45, 'Petunjuk lokasi balai pertemuan umum'), (45, 'Peringatan kawasan padat pejalan kaki');

-- ============================================================================
-- DATA UJI SESI PERMAINAN & JAWABAN SESI
-- ============================================================================
INSERT INTO sesi_permainan (id_sesi, id_pemain, id_tingkat, waktu_mulai, waktu_selesai, skor, jumlah_benar, jumlah_salah, nyawa_tersisa, status) VALUES
  (1, 1, 1, '2026-11-28 08:10:00', '2026-11-28 08:13:20', 840, 9, 1, 2, 'Selesai'),
  (2, 2, 1, '2026-11-29 09:05:00', '2026-11-29 09:08:45', 710, 8, 2, 1, 'Selesai'),
  (3, 3, 2, '2026-11-30 10:15:00', '2026-11-30 10:21:10', 1120, 13, 2, 1, 'Selesai'),
  (4, 1, 2, '2026-12-01 11:00:00', '2026-12-01 11:04:30', 540, 6, 3, 0, 'Kalah'),
  (5, 5, 1, '2026-12-02 08:40:00', '2026-12-02 08:43:15', 910, 10, 0, 3, 'Selesai');

INSERT INTO jawaban_sesi (id_sesi, urutan, id_rambu, id_pengecoh_dipilih, status_jawaban, waktu_respons) VALUES
  (1, 1, 1, NULL, 'Benar', 5.2),
  (1, 2, 2, NULL, 'Benar', 6.8),
  (1, 3, 3, NULL, 'Benar', 4.5),
  (1, 4, 4, 10,   'Salah', 12.4),
  (1, 5, 5, NULL, 'Benar', 7.1),
  (2, 1, 6, NULL, 'Benar', 8.0),
  (2, 2, 7, NULL, 'Benar', 6.3),
  (2, 3, 8, 22,   'Salah', 15.2),
  (2, 4, 9, NULL, 'Waktu Habis', 60.0),
  (3, 1, 11, NULL, 'Benar', 7.5),
  (3, 2, 12, NULL, 'Benar', 9.2),
  (3, 3, 13, 37,   'Salah', 18.0),
  (4, 1, 14, NULL, 'Benar', 8.5),
  (4, 2, 15, 43,   'Salah', 14.0),
  (5, 1, 10, NULL, 'Benar', 4.1),
  (5, 2, 1,  NULL, 'Benar', 3.8);
