-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 13, 2026 at 09:27 PM
-- Server version: 8.0-MySQL (XAMPP)
-- PHP Version: 8.2.12
--
-- Proyek     : Game Edukasi Rambu-Rambu Lalu Lintas (Tahap 2)
-- Mahasiswa  : Muhamad Rizki Hidayat (NIM: 20250810017) - TINFC-2025-04
-- Mata Kuliah: Pemrograman Desktop (TINFCW242108) - Universitas Kuningan

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- ------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `game_rambu_lalu_lintas`
--

/*!40000 DROP DATABASE IF EXISTS `game_rambu_lalu_lintas`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `game_rambu_lalu_lintas` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `game_rambu_lalu_lintas`;

--
-- Table structure for table `jawaban_sesi`
--

DROP TABLE IF EXISTS `jawaban_sesi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `jawaban_sesi` (
  `id_jawaban` int(11) NOT NULL AUTO_INCREMENT,
  `id_sesi` int(11) NOT NULL,
  `urutan` int(11) NOT NULL,
  `id_rambu` int(11) NOT NULL,
  `id_pengecoh_dipilih` int(11) DEFAULT NULL,
  `status_jawaban` enum('Benar','Salah','Waktu Habis') NOT NULL,
  `waktu_respons` decimal(4,1) NOT NULL,
  PRIMARY KEY (`id_jawaban`),
  UNIQUE KEY `uq_jawaban_urutan` (`id_sesi`,`urutan`),
  KEY `fk_jawaban_rambu` (`id_rambu`),
  KEY `fk_jawaban_pengecoh` (`id_pengecoh_dipilih`),
  CONSTRAINT `fk_jawaban_pengecoh` FOREIGN KEY (`id_pengecoh_dipilih`) REFERENCES `pengecoh_rambu` (`id_pengecoh`) ON UPDATE CASCADE,
  CONSTRAINT `fk_jawaban_rambu` FOREIGN KEY (`id_rambu`) REFERENCES `rambu` (`id_rambu`) ON UPDATE CASCADE,
  CONSTRAINT `fk_jawaban_sesi` FOREIGN KEY (`id_sesi`) REFERENCES `sesi_permainan` (`id_sesi`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jawaban_sesi`
--

LOCK TABLES `jawaban_sesi` WRITE;
/*!40000 ALTER TABLE `jawaban_sesi` DISABLE KEYS */;
INSERT INTO `jawaban_sesi` VALUES (1,1,1,1,NULL,'Benar',5.2),(2,1,2,2,NULL,'Benar',6.8),(3,1,3,3,NULL,'Benar',4.5),(4,1,4,4,10,'Salah',12.4),(5,1,5,5,NULL,'Benar',7.1),(6,2,1,6,NULL,'Benar',8.0),(7,2,2,7,NULL,'Benar',6.3),(8,2,3,8,22,'Salah',15.2),(9,2,4,9,NULL,'Waktu Habis',60.0),(10,3,1,11,NULL,'Benar',7.5),(11,3,2,12,NULL,'Benar',9.2),(12,3,3,13,37,'Salah',18.0),(13,4,1,14,NULL,'Benar',8.5),(14,4,2,15,43,'Salah',14.0),(15,5,1,10,NULL,'Benar',4.1),(16,5,2,1,NULL,'Benar',3.8);
/*!40000 ALTER TABLE `jawaban_sesi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kategori_rambu`
--

DROP TABLE IF EXISTS `kategori_rambu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `kategori_rambu` (
  `id_kategori` int(11) NOT NULL AUTO_INCREMENT,
  `nama_kategori` varchar(30) NOT NULL,
  `keterangan` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`id_kategori`),
  UNIQUE KEY `uq_kategori_nama` (`nama_kategori`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kategori_rambu`
--

LOCK TABLES `kategori_rambu` WRITE;
/*!40000 ALTER TABLE `kategori_rambu` DISABLE KEYS */;
INSERT INTO `kategori_rambu` VALUES (1,'Peringatan','Memberi peringatan adanya bahaya atau kondisi berbahaya di depan'),(2,'Larangan','Menyatakan perbuatan yang dilarang dilakukan pengguna jalan'),(3,'Perintah','Menyatakan perintah yang wajib dilakukan pengguna jalan'),(4,'Petunjuk','Memberi petunjuk, informasi, atau fasilitas bagi pengguna jalan');
/*!40000 ALTER TABLE `kategori_rambu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pemain`
--

DROP TABLE IF EXISTS `pemain`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pemain` (
  `id_pemain` int(11) NOT NULL AUTO_INCREMENT,
  `id_pengguna` int(11) NOT NULL,
  `nis` varchar(20) DEFAULT NULL,
  `kelas` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`id_pemain`),
  UNIQUE KEY `uq_pemain_pengguna` (`id_pengguna`),
  UNIQUE KEY `uq_pemain_nis` (`nis`),
  CONSTRAINT `fk_pemain_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pemain`
--

LOCK TABLES `pemain` WRITE;
/*!40000 ALTER TABLE `pemain` DISABLE KEYS */;
INSERT INTO `pemain` VALUES (1,2,'ID-001','Umum'),(2,3,'ID-002','Umum'),(3,4,'ID-003','Komunitas'),(4,5,'ID-004','Komunitas'),(5,6,'ID-005','Umum');
/*!40000 ALTER TABLE `pemain` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pengecoh_rambu`
--

DROP TABLE IF EXISTS `pengecoh_rambu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pengecoh_rambu` (
  `id_pengecoh` int(11) NOT NULL AUTO_INCREMENT,
  `id_rambu` int(11) NOT NULL,
  `teks_pengecoh` varchar(150) NOT NULL,
  PRIMARY KEY (`id_pengecoh`),
  UNIQUE KEY `uq_pengecoh` (`id_rambu`,`teks_pengecoh`),
  CONSTRAINT `fk_pengecoh_rambu` FOREIGN KEY (`id_rambu`) REFERENCES `rambu` (`id_rambu`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=136 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pengecoh_rambu`
--

LOCK TABLES `pengecoh_rambu` WRITE;
/*!40000 ALTER TABLE `pengecoh_rambu` DISABLE KEYS */;
INSERT INTO `pengecoh_rambu` VALUES (1,1,'Dilarang masuk bagi semua kendaraan'),(3,1,'Petunjuk tempat penyeberangan pejalan kaki'),(2,1,'Wajib berjalan lurus mengikuti lajur'),(4,2,'Peringatan permukaan jalan licin'),(5,2,'Petunjuk fasilitas tempat parkir'),(6,2,'Wajib mengikuti arah panah ke kiri'),(7,3,'Dilarang parkir di sepanjang tepi jalan'),(9,3,'Peringatan tikungan tajam ke kanan'),(8,3,'Petunjuk menuju rumah sakit terdekat'),(10,4,'Dilarang berhenti dalam keadaan apa pun'),(12,4,'Peringatan area penyeberangan umum'),(11,4,'Tempat parkir khusus sepeda motor'),(15,5,'Dilarang mendahului kendaraan lain'),(13,5,'Kendaraan wajib berjalan pelan'),(14,5,'Petunjuk lokasi pemberhentian bus'),(16,6,'Dilarang berjalan lurus di persimpangan'),(17,6,'Peringatan jalan menyempit di depan'),(18,6,'Petunjuk jalan satu arah ke kanan'),(19,7,'Larangan pejalan kaki melintas di jalan'),(20,7,'Peringatan jalan berlubang di depan'),(21,7,'Wajib berbelok ke kiri sebelum simpang'),(22,8,'Larangan membunyikan klakson di pasar'),(24,8,'Peringatan jembatan sempit di depan'),(23,8,'Petunjuk lokasi tempat ibadah'),(25,9,'Dilarang melintas bagi mobil penumpang'),(26,9,'Petunjuk area cuci kendaraan bermotor'),(27,9,'Wajib menyalakan lampu jarak jauh'),(29,10,'Jarak menuju kota berikutnya 40 kilometer'),(28,10,'Kecepatan minimal wajib 40 km per jam'),(30,10,'Peringatan tanjakan sepanjang 40 meter'),(32,11,'Dilarang parkir di jalan menurun'),(31,11,'Peringatan jalan menanjak terjal'),(33,11,'Petunjuk menuju tempat wisata bukit'),(35,12,'Dilarang berbelok ke arah kiri'),(36,12,'Petunjuk jalan satu arah ke kiri'),(34,12,'Wajib berbelok ke kiri di persimpangan'),(38,13,'Dilarang berbelok ke arah kanan'),(39,13,'Petunjuk jalur khusus kendaraan berat'),(37,13,'Wajib berbelok ke kanan segera'),(41,14,'Larangan pejalan kaki melintasi trotoar'),(40,14,'Petunjuk lokasi taman kota'),(42,14,'Wajib membunyikan klakson berkali-kali'),(44,15,'Dilarang lurus pada persimpangan'),(43,15,'Petunjuk lokasi rumah sakit terdekat'),(45,15,'Wajib memutar balik sebelum simpang'),(47,16,'Larangan berhenti saat lampu hijau'),(46,16,'Petunjuk lokasi bengkel resmi terdekat'),(48,16,'Wajib menyalakan lampu hazard'),(49,17,'Peringatan tikungan tajam ke kiri'),(51,17,'Petunjuk jalur khusus sepeda ke kiri'),(50,17,'Wajib berbelok ke arah kiri'),(53,18,'Peringatan tikungan ganda ke kanan'),(54,18,'Petunjuk jalan keluar menuju tol'),(52,18,'Wajib berbelok ke arah kanan'),(56,19,'Peringatan jalan buntu di depan'),(57,19,'Petunjuk area putar balik resmi'),(55,19,'Wajib memutar balik sebelum rambu'),(59,20,'Peringatan dua mobil berdampingan'),(60,20,'Petunjuk jalur khusus mobil pribadi'),(58,20,'Wajib mendahului dari lajur kiri'),(61,21,'Jalur khusus bagi sepeda motor'),(63,21,'Peringatan banyak sepeda motor melintas'),(62,21,'Tempat parkir resmi sepeda motor'),(64,22,'Dilarang berbelok ke arah kiri'),(65,22,'Peringatan jalan miring ke kiri'),(66,22,'Petunjuk tempat istirahat di kiri'),(67,23,'Dilarang berbelok ke arah kanan'),(68,23,'Peringatan tikungan tajam ke kanan'),(69,23,'Petunjuk arah menuju stasiun'),(70,24,'Larangan sepeda melintas di jalan'),(72,24,'Peringatan banyak pesepeda menyeberang'),(71,24,'Tempat penjualan dan servis sepeda'),(73,25,'Dilarang parkir di sepanjang jalan'),(74,25,'Petunjuk pos polisi lalu lintas'),(75,25,'Wajib berhenti untuk pemeriksaan'),(78,26,'Dilarang melintas saat hujan deras'),(76,26,'Peringatan jembatan angkat di depan'),(77,26,'Petunjuk lokasi kolam renang umum'),(81,27,'Larangan kendaraan roda empat masuk'),(79,27,'Petunjuk pelebaran lajur jalan tol'),(80,27,'Wajib menggunakan lajur paling kanan'),(84,28,'Dilarang menggunakan gigi rendah'),(82,28,'Peringatan jalan menurun tajam'),(83,28,'Petunjuk area perkemahan pegunungan'),(86,29,'Larangan membuang sampah di tebing'),(87,29,'Peringatan perbaikan permukaan aspal'),(85,29,'Petunjuk lokasi pertambangan batu'),(89,30,'Larangan berhenti di dekat jembatan'),(88,30,'Petunjuk lokasi stasiun kereta api'),(90,30,'Wajib melaju cepat melewati rel'),(92,31,'Larangan kereta api melintas malam'),(91,31,'Petunjuk museum kereta api lokal'),(93,31,'Wajib membunyikan klakson di rel'),(95,32,'Larangan pekerja melintas di jalan'),(94,32,'Petunjuk area pembuangan tanah proyek'),(96,32,'Wajib parkir di pinggir area proyek'),(98,33,'Larangan melingkari taman kota'),(99,33,'Petunjuk arah menuju pusat kota'),(97,33,'Wajib memutar balik sebelum simpang'),(102,34,'Larangan mendahului di jalan tol'),(100,34,'Petunjuk jalan satu arah ke depan'),(101,34,'Wajib berpindah ke lajur paling kanan'),(105,35,'Peringatan kebisingan di kawasan pabrik'),(104,35,'Petunjuk lokasi toko peralatan musik'),(103,35,'Wajib membunyikan klakson di tikungan'),(107,36,'Peringatan banyak pejalan kaki melintas'),(106,36,'Petunjuk jalur khusus pejalan kaki'),(108,36,'Wajib menyeberang melalui zebra cross'),(111,37,'Peringatan banyak sepeda di depan'),(110,37,'Petunjuk tempat penyewaan sepeda'),(109,37,'Wajib bersepeda di lajur kanan'),(112,38,'Jalur khusus kendaraan angkutan barang'),(114,38,'Peringatan banyak truk keluar masuk'),(113,38,'Petunjuk terminal bongkar muat truk'),(115,39,'Batas lebar jalan maksimal 3,5 meter'),(116,39,'Jarak jembatan di depan 3,5 kilometer'),(117,39,'Kecepatan minimal 35 km per jam'),(118,40,'Dilarang memutar di sekitar bundaran'),(119,40,'Peringatan jalan licin di bundaran'),(120,40,'Petunjuk area daur ulang sampah'),(121,41,'Larangan pejalan kaki memasuki area'),(123,41,'Peringatan kawasan taman rekreasi umum'),(122,41,'Petunjuk tempat penyeberangan bawah tanah'),(125,42,'Jarak menuju pintu tol 60 kilometer'),(124,42,'Kecepatan dilarang melebihi 60 km per jam'),(126,42,'Peringatan batas muatan maksimal 60 ton'),(127,43,'Larangan membawa bahan mudah terbakar'),(129,43,'Peringatan tumpahan minyak di jalan'),(128,43,'Petunjuk lokasi bengkel resmi mobil'),(132,44,'Larangan memutar balik di gang'),(131,44,'Peringatan persimpangan tiga di depan'),(130,44,'Wajib berhenti sebelum ujung jalan'),(133,45,'Larangan parkir di depan gedung umum'),(135,45,'Peringatan kawasan padat pejalan kaki'),(134,45,'Petunjuk lokasi balai pertemuan umum');
/*!40000 ALTER TABLE `pengecoh_rambu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pengguna`
--

DROP TABLE IF EXISTS `pengguna`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pengguna` (
  `id_pengguna` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(30) NOT NULL,
  `nama_lengkap` varchar(60) NOT NULL,
  `kata_sandi` char(64) NOT NULL,
  `garam` char(32) NOT NULL,
  `peran` enum('Staf IT','Pemain') NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  `dibuat_pada` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id_pengguna`),
  UNIQUE KEY `uq_pengguna_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pengguna`
--

LOCK TABLES `pengguna` WRITE;
/*!40000 ALTER TABLE `pengguna` DISABLE KEYS */;
INSERT INTO `pengguna` VALUES (1,'StafIT','Muhamad Rizki Hidayat','0212b518b03b50cc62a0dadc9e897f48190e21e0af3ba93665b4b0085885e265','a1b2c3d4e5f60718293a4b5c6d7e8f90','Staf IT',1,'2026-12-13 21:25:25'),(2,'Lita','Lita Widya Putri','ed59d9bce629caccf78345eeae5d396529cf389bef2afa1765d71532c3e1e78a','11223344556677889900aabbccddeeff','Pemain',1,'2026-12-13 21:25:25'),(3,'Firda','Finda Farhana','8d24e231e0ac45518f8e226e7596fd00e1eaa62b38735880788a880912364a11','22334455667788990011bbccddeeffaa','Pemain',1,'2026-12-13 21:25:25'),(4,'Sherin','Sherin Tri Aprilia Pangesti','0796f07f7b1c0f44d6fe51a1243e0c3fcd2094ddad3ea0b05d95196eb61c5d14','33445566778899001122ccddeeffaabb','Pemain',1,'2026-12-13 21:25:25'),(5,'Siti','Siti Puspita Indriyanti','c6d97c384e12e16a9b41adec696a76fdaf90c6bfa2cd48e6e003b9b49da2dfcf','44556677889900112233ddeeffaabbcc','Pemain',1,'2026-12-13 21:25:25'),(6,'Ziyad','Ziyad Hakim Ayyasi','c3d0535f95ae641d75590b6646336ce5a9f4192fcc88545f97d9971b83e841d0','55667788990011223344eeffaabbccdd','Pemain',1,'2026-12-13 21:25:25');
/*!40000 ALTER TABLE `pengguna` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rambu`
--

DROP TABLE IF EXISTS `rambu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `rambu` (
  `id_rambu` int(11) NOT NULL AUTO_INCREMENT,
  `nama_rambu` varchar(80) NOT NULL,
  `id_kategori` int(11) NOT NULL,
  `id_tingkat` tinyint(4) NOT NULL,
  `arti_rambu` varchar(150) NOT NULL,
  `berkas_gambar` varchar(150) NOT NULL,
  `penjelasan` varchar(300) NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  `ditambahkan_oleh` int(11) NOT NULL,
  `dibuat_pada` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id_rambu`),
  UNIQUE KEY `uq_rambu_nama` (`nama_rambu`),
  KEY `fk_rambu_kategori` (`id_kategori`),
  KEY `fk_rambu_tingkat` (`id_tingkat`),
  KEY `fk_rambu_pengguna` (`ditambahkan_oleh`),
  CONSTRAINT `fk_rambu_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori_rambu` (`id_kategori`) ON UPDATE CASCADE,
  CONSTRAINT `fk_rambu_pengguna` FOREIGN KEY (`ditambahkan_oleh`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE,
  CONSTRAINT `fk_rambu_tingkat` FOREIGN KEY (`id_tingkat`) REFERENCES `tingkat_kesulitan` (`id_tingkat`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rambu`
--

LOCK TABLES `rambu` WRITE;
/*!40000 ALTER TABLE `rambu` DISABLE KEYS */;
INSERT INTO `rambu` VALUES (1,'Rambu Peringatan Hati-Hati',1,1,'Peringatan adanya potensi bahaya di depan','gambar_rambu/rambu_peringatan_hati_hati.png','Rambu tanda seru memberi peringatan agar pengendara meningkatkan kewaspadaan terhadap bahaya di depan.',1,1,'2026-12-13 21:25:25'),(2,'Rambu Larangan Masuk',2,1,'Dilarang masuk bagi semua jenis kendaraan','gambar_rambu/rambu_larangan_masuk.png','Rambu lingkaran merah dengan garis putih melintang melarang semua kendaraan memasuki jalur tersebut.',1,1,'2026-12-13 21:25:25'),(3,'Rambu Larangan Stop',2,1,'Kendaraan wajib berhenti sejenak untuk memastikan jalan aman','gambar_rambu/rambu_larangan_stop.png','Rambu segi delapan merah bertuliskan STOP mewajibkan pengendara berhenti sejenak sebelum melaju kembali.',1,1,'2026-12-13 21:25:25'),(4,'Rambu Larangan Parkir',2,1,'Dilarang memarkir kendaraan di area rambu','gambar_rambu/rambu_larangan_parkir.png','Huruf P yang dicoret miring merah menandakan kendaraan dilarang parkir, namun masih boleh berhenti sejenak.',1,1,'2026-12-13 21:25:25'),(5,'Rambu Larangan Berhenti',2,1,'Dilarang berhenti dan dilarang parkir di sepanjang area rambu','gambar_rambu/rambu_larangan_berhenti.png','Huruf S dengan tanda silang merah berarti kendaraan dilarang berhenti maupun parkir di titik tersebut.',1,1,'2026-12-13 21:25:25'),(6,'Rambu Perintah Wajib Lurus',3,1,'Pengendara wajib berjalan lurus mengikuti arah panah','gambar_rambu/rambu_perintah_lurus.png','Rambu lingkaran biru dengan panah putih ke atas memerintahkan kendaraan untuk tetap berjalan lurus.',1,1,'2026-12-13 21:25:25'),(7,'Rambu Petunjuk Zebra Cross',4,1,'Petunjuk lokasi penyeberangan khusus pejalan kaki','gambar_rambu/rambu_petunjuk_zebra_cross.png','Rambu biru bergambar orang menyeberang menandakan lokasi zebra cross tempat pejalan kaki melintas.',1,1,'2026-12-13 21:25:25'),(8,'Rambu Petunjuk Rumah Sakit',4,1,'Petunjuk lokasi fasilitas layanan kesehatan atau rumah sakit','gambar_rambu/rambu_petunjuk_rumah_sakit.png','Rambu persegi biru dengan lambang palang merah menunjukkan keberadaan rumah sakit terdekat.',1,1,'2026-12-13 21:25:25'),(9,'Rambu Peringatan Jalan Licin',1,1,'Peringatan permukaan jalan licin, kurangi kecepatan','gambar_rambu/rambu_peringatan_jalan_licin.png','Gambar mobil dengan jejak ban berliku memperingatkan jalan licin terutama saat hujan turun.',1,1,'2026-12-13 21:25:25'),(10,'Rambu Batas Kecepatan 40 km/jam',2,1,'Kecepatan kendaraan dilarang melebihi 40 km per jam','gambar_rambu/rambu_larangan_kecepatan_40.png','Angka 40 di dalam lingkaran merah menetapkan batas kecepatan tertinggi 40 km/jam, umum di dekat kawasan padat pejalan kaki.',1,1,'2026-12-13 21:25:25'),(11,'Rambu Peringatan Turunan Curam',1,2,'Peringatan jalan menurun tajam, gunakan gigi rendah','gambar_rambu/rambu_peringatan_turunan_curam.png','Rambu kuning dengan bidang miring menurun mengingatkan pengendara untuk mengendalikan rem dan gigi rendah.',1,1,'2026-12-13 21:25:25'),(12,'Rambu Peringatan Tikungan Tajam Kiri',1,2,'Peringatan terdapat tikungan tajam ke arah kiri','gambar_rambu/rambu_peringatan_hati_hati.png','Memberi peringatan dini agar pengendara memperlambat laju menjelang tikungan tajam ke kiri.',1,1,'2026-12-13 21:25:25'),(13,'Rambu Peringatan Tikungan Tajam Kanan',1,2,'Peringatan terdapat tikungan tajam ke arah kanan','gambar_rambu/rambu_peringatan_hati_hati.png','Memberi peringatan bahwa jalan di depan menikung tajam ke kanan sehingga perlu mengurangi kecepatan.',1,1,'2026-12-13 21:25:25'),(14,'Rambu Peringatan Kawasan Penyeberangan',1,2,'Peringatan area kawasan ramai atau banyak pejalan kaki melintas','gambar_rambu/rambu_peringatan_hati_hati.png','Dipasang di sekitar kawasan fasilitas umum dan taman agar pengendara melambat dan waspada.',1,1,'2026-12-13 21:25:25'),(15,'Rambu Peringatan Persimpangan Empat',1,2,'Peringatan akan memasuki persimpangan empat jalan','gambar_rambu/rambu_peringatan_hati_hati.png','Mengingatkan pengendara bahwa di depan terdapat perempatan sehingga harus waspada kendaraan dari arah lain.',1,1,'2026-12-13 21:25:25'),(16,'Rambu Peringatan Lampu Lalu Lintas',1,2,'Peringatan di depan terdapat alat pemberi isyarat lalu lintas','gambar_rambu/rambu_peringatan_hati_hati.png','Pengendara diminta bersiap mematuhi lampu merah, kuning, dan hijau yang berada di depan.',1,1,'2026-12-13 21:25:25'),(17,'Rambu Larangan Belok Kiri',2,2,'Kendaraan dilarang berbelok ke arah kiri','gambar_rambu/rambu_larangan_masuk.png','Tanda panah belok kiri yang dicoret merah melarang pengendara membelok ke kiri demi kelancaran lalu lintas.',1,1,'2026-12-13 21:25:25'),(18,'Rambu Larangan Belok Kanan',2,2,'Kendaraan dilarang berbelok ke arah kanan','gambar_rambu/rambu_larangan_masuk.png','Melarang pengendara berbelok ke kanan karena dapat membahayakan arus kendaraan dari arah berlawanan.',1,1,'2026-12-13 21:25:25'),(19,'Rambu Larangan Putar Balik',2,2,'Kendaraan dilarang memutar balik arah di lokasi rambu','gambar_rambu/rambu_larangan_stop.png','Panah putar balik yang dicoret merah mencegah kemacetan dan tabrakan akibat manuver putar balik mendadak.',1,1,'2026-12-13 21:25:25'),(20,'Rambu Larangan Mendahului',2,2,'Dilarang mendahului kendaraan lain di sepanjang ruas jalan ini','gambar_rambu/rambu_larangan_kecepatan_40.png','Dipasang pada jalan sempit, tanjakan, atau tikungan untuk mencegah tabrakan dari arah berlawanan.',1,1,'2026-12-13 21:25:25'),(21,'Rambu Larangan Sepeda Motor',2,2,'Sepeda motor dilarang melintas di jalur atau jalan ini','gambar_rambu/rambu_larangan_masuk.png','Melarang sepeda motor memasuki ruas jalan tertentu seperti jalan tol atau jalur khusus pejalan kaki.',1,1,'2026-12-13 21:25:25'),(22,'Rambu Perintah Wajib Belok Kiri',3,2,'Pengendara wajib berbelok ke arah kiri mengikuti panah','gambar_rambu/rambu_perintah_lurus.png','Lingkaran biru dengan panah ke kiri mewajibkan semua kendaraan membelok ke kiri pada persimpangan.',1,1,'2026-12-13 21:25:25'),(23,'Rambu Perintah Wajib Belok Kanan',3,2,'Pengendara wajib berbelok ke arah kanan mengikuti panah','gambar_rambu/rambu_perintah_lurus.png','Lingkaran biru dengan panah ke kanan mewajibkan kendaraan mengikuti arah belok kanan.',1,1,'2026-12-13 21:25:25'),(24,'Rambu Perintah Jalur Sepeda',3,2,'Jalur wajib khusus bagi pengendara sepeda','gambar_rambu/rambu_perintah_lurus.png','Rambu biru bergambar sepeda menetapkan lajur tersebut khusus digunakan oleh pesepeda agar aman.',1,1,'2026-12-13 21:25:25'),(25,'Rambu Petunjuk Tempat Parkir',4,2,'Petunjuk area yang diperbolehkan untuk memarkir kendaraan','gambar_rambu/rambu_petunjuk_zebra_cross.png','Rambu persegi biru bertuliskan huruf P putih menandakan lokasi parkir resmi bagi kendaraan.',1,1,'2026-12-13 21:25:25'),(26,'Rambu Peringatan Jalan Bergelombang',1,3,'Peringatan permukaan jalan tidak rata atau bergelombang','gambar_rambu/rambu_peringatan_jalan_licin.png','Pengendara harus mengurangi kecepatan agar kendaraan tetap stabil saat melewati permukaan bergelombang.',1,1,'2026-12-13 21:25:25'),(27,'Rambu Peringatan Penyempitan Jalan',1,3,'Peringatan badan jalan di depan menyempit dari kedua sisi','gambar_rambu/rambu_peringatan_turunan_curam.png','Mengingatkan pengendara untuk antre bergantian dan tidak saling mendahului di bagian jalan yang sempit.',1,1,'2026-12-13 21:25:25'),(28,'Rambu Peringatan Tanjakan Terjal',1,3,'Peringatan jalan menanjak curam, siapkan gigi rendah','gambar_rambu/rambu_peringatan_turunan_curam.png','Pengendara perlu menjaga jarak aman dan memakai gigi rendah agar kendaraan kuat menanjak.',1,1,'2026-12-13 21:25:25'),(29,'Rambu Peringatan Longsoran Batu',1,3,'Peringatan daerah rawan longsor atau runtuhan batu dari tebing','gambar_rambu/rambu_peringatan_hati_hati.png','Pengendara diminta waspada terhadap potensi material batu jatuh di jalan perbukitan dan tidak berhenti lama.',1,1,'2026-12-13 21:25:25'),(30,'Rambu Peringatan Perlintasan Kereta Berpalang',1,3,'Peringatan di depan terdapat perlintasan kereta api berpintu','gambar_rambu/rambu_peringatan_hati_hati.png','Mengingatkan pengendara untuk bersiap berhenti saat palang pintu kereta api mulai diturunkan.',1,1,'2026-12-13 21:25:25'),(31,'Rambu Peringatan Perlintasan Kereta Tanpa Palang',1,3,'Peringatan perlintasan sebidang kereta api tanpa pintu palang','gambar_rambu/rambu_peringatan_hati_hati.png','Pengendara wajib berhenti, menengok kanan-kiri, dan memastikan tidak ada kereta api sebelum melintas.',1,1,'2026-12-13 21:25:25'),(32,'Rambu Peringatan Pekerjaan Jalan',1,3,'Peringatan sedang ada pekerjaan perbaikan jalan di depan','gambar_rambu/rambu_peringatan_hati_hati.png','Pengendara diminta memperlambat laju dan mengikuti arahan petugas pengatur lalu lintas di area proyek.',1,1,'2026-12-13 21:25:25'),(33,'Rambu Peringatan Bundaran',1,3,'Peringatan di depan terdapat persimpangan berbentuk bundaran','gambar_rambu/rambu_peringatan_hati_hati.png','Pengendara harus melambat dan mendahulukan kendaraan yang sudah melaju di dalam lingkaran bundaran.',1,1,'2026-12-13 21:25:25'),(34,'Rambu Peringatan Lalu Lintas Dua Arah',1,3,'Peringatan jalan di depan berubah menjadi lalu lintas dua arah','gambar_rambu/rambu_peringatan_hati_hati.png','Pengendara harus tetap berada di lajur kiri karena kendaraan dari arah berlawanan melintas di jalur yang sama.',1,1,'2026-12-13 21:25:25'),(35,'Rambu Larangan Bunyikan Klakson',2,3,'Dilarang membunyikan isyarat suara atau klakson','gambar_rambu/rambu_larangan_berhenti.png','Umumnya dipasang di depan rumah sakit, perpustakaan, atau tempat ibadah untuk menjaga ketenangan lingkungan.',1,1,'2026-12-13 21:25:25'),(36,'Rambu Larangan Pejalan Kaki',2,3,'Pejalan kaki dilarang melintas di ruas jalan ini','gambar_rambu/rambu_larangan_masuk.png','Dipasang di jalan bebas hambatan atau terowongan berbahaya yang tidak memiliki trotoar bagi pejalan kaki.',1,1,'2026-12-13 21:25:25'),(37,'Rambu Larangan Sepeda',2,3,'Sepeda dilarang memasuki ruas jalan ini','gambar_rambu/rambu_larangan_parkir.png','Melarang pengendara sepeda melintas di jalur cepat demi keselamatan pesepeda.',1,1,'2026-12-13 21:25:25'),(38,'Rambu Larangan Kendaraan Berat / Truk',2,3,'Mobil barang atau truk dilarang melintas di ruas jalan ini','gambar_rambu/rambu_larangan_stop.png','Diterapkan pada jalan pemukiman atau jembatan dengan daya dukung terbatas agar jalan tidak rusak.',1,1,'2026-12-13 21:25:25'),(39,'Rambu Larangan Tinggi Maksimal 3.5 Meter',2,3,'Kendaraan dengan tinggi lebih dari 3,5 meter dilarang masuk','gambar_rambu/rambu_larangan_kecepatan_40.png','Dipasang sebelum terowongan, jembatan penyeberangan, atau portal agar kendaraan tinggi tidak tersangkut.',1,1,'2026-12-13 21:25:25'),(40,'Rambu Perintah Wajib Mengikuti Bundaran',3,3,'Kendaraan wajib berjalan searah jarum jam mengelilingi bundaran','gambar_rambu/rambu_perintah_lurus.png','Lingkaran biru dengan tiga panah melingkar mewajibkan kendaraan mengikuti arus resmi bundaran.',1,1,'2026-12-13 21:25:25'),(41,'Rambu Perintah Lajur Khusus Pejalan Kaki',3,3,'Jalur wajib khusus bagi pejalan kaki (trotoar/pedestrian)','gambar_rambu/rambu_perintah_lurus.png','Menetapkan jalur yang hanya boleh digunakan pejalan kaki sehingga kendaraan bermotor dilarang masuk.',1,1,'2026-12-13 21:25:25'),(42,'Rambu Perintah Wajib Kecepatan Minimal 60',3,3,'Kendaraan wajib melaju dengan kecepatan minimal 60 km per jam','gambar_rambu/rambu_perintah_lurus.png','Lingkaran biru bertuliskan angka 60 pada jalan tol mewajibkan kendaraan tidak melaju terlalu lambat.',1,1,'2026-12-13 21:25:25'),(43,'Rambu Petunjuk SPBU / Pom Bensin',4,3,'Petunjuk lokasi Stasiun Pengisian Bahan Bakar Umum (SPBU)','gambar_rambu/rambu_petunjuk_rumah_sakit.png','Rambu biru bergambar pompa bahan bakar menginformasikan jarak atau lokasi SPBU terdekat.',1,1,'2026-12-13 21:25:25'),(44,'Rambu Petunjuk Jalan Buntu',4,3,'Petunjuk bahwa ruas jalan di depan buntu atau tidak tembus','gambar_rambu/rambu_petunjuk_zebra_cross.png','Rambu persegi biru bergaris huruf T dengan ujung merah memberi tahu kendaraan bahwa jalan tidak berlanjut.',1,1,'2026-12-13 21:25:25'),(45,'Rambu Petunjuk Masjid / Tempat Ibadah',4,3,'Petunjuk lokasi tempat ibadah masjid di sekitar jalan','gambar_rambu/rambu_petunjuk_rumah_sakit.png','Rambu biru berlambang kubah masjid memudahkan pengguna jalan menemukan tempat ibadah terdekat.',1,1,'2026-12-13 21:25:25');
/*!40000 ALTER TABLE `rambu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sesi_permainan`
--

DROP TABLE IF EXISTS `sesi_permainan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sesi_permainan` (
  `id_sesi` int(11) NOT NULL AUTO_INCREMENT,
  `id_pemain` int(11) NOT NULL,
  `id_tingkat` tinyint(4) NOT NULL,
  `waktu_mulai` datetime NOT NULL,
  `waktu_selesai` datetime NOT NULL,
  `skor` int(11) NOT NULL DEFAULT 0,
  `jumlah_benar` int(11) NOT NULL DEFAULT 0,
  `jumlah_salah` int(11) NOT NULL DEFAULT 0,
  `nyawa_tersisa` int(11) NOT NULL DEFAULT 0,
  `status` enum('Selesai','Kalah','Dihentikan') NOT NULL,
  PRIMARY KEY (`id_sesi`),
  KEY `fk_sesi_pemain` (`id_pemain`),
  KEY `fk_sesi_tingkat` (`id_tingkat`),
  CONSTRAINT `fk_sesi_pemain` FOREIGN KEY (`id_pemain`) REFERENCES `pemain` (`id_pemain`) ON UPDATE CASCADE,
  CONSTRAINT `fk_sesi_tingkat` FOREIGN KEY (`id_tingkat`) REFERENCES `tingkat_kesulitan` (`id_tingkat`) ON UPDATE CASCADE,
  CONSTRAINT `ck_sesi_nilai` CHECK (`skor` >= 0 and `jumlah_benar` >= 0 and `jumlah_salah` >= 0 and `nyawa_tersisa` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sesi_permainan`
--

LOCK TABLES `sesi_permainan` WRITE;
/*!40000 ALTER TABLE `sesi_permainan` DISABLE KEYS */;
INSERT INTO `sesi_permainan` VALUES (1,1,1,'2026-11-28 08:10:00','2026-11-28 08:13:20',840,9,1,2,'Selesai'),(2,2,1,'2026-11-29 09:05:00','2026-11-29 09:08:45',710,8,2,1,'Selesai'),(3,3,2,'2026-11-30 10:15:00','2026-11-30 10:21:10',1120,13,2,1,'Selesai'),(4,1,2,'2026-12-01 11:00:00','2026-12-01 11:04:30',540,6,3,0,'Kalah'),(5,5,1,'2026-12-02 08:40:00','2026-12-02 08:43:15',910,10,0,3,'Selesai');
/*!40000 ALTER TABLE `sesi_permainan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tingkat_kesulitan`
--

DROP TABLE IF EXISTS `tingkat_kesulitan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tingkat_kesulitan` (
  `id_tingkat` tinyint(4) NOT NULL,
  `nama_tingkat` varchar(20) NOT NULL,
  `jumlah_soal` int(11) NOT NULL,
  `batas_waktu` int(11) NOT NULL,
  `jumlah_nyawa` int(11) NOT NULL,
  `skor_per_soal` int(11) NOT NULL,
  PRIMARY KEY (`id_tingkat`),
  UNIQUE KEY `uq_tingkat_nama` (`nama_tingkat`),
  CONSTRAINT `ck_tingkat_id` CHECK (`id_tingkat` between 1 and 3),
  CONSTRAINT `ck_tingkat_nilai` CHECK (`jumlah_soal` > 0 and `batas_waktu` > 0 and `jumlah_nyawa` > 0 and `skor_per_soal` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tingkat_kesulitan`
--

LOCK TABLES `tingkat_kesulitan` WRITE;
/*!40000 ALTER TABLE `tingkat_kesulitan` DISABLE KEYS */;
INSERT INTO `tingkat_kesulitan` VALUES (1,'Mudah',10,60,3,100),(2,'Sedang',15,45,3,100),(3,'Sulit',20,30,3,100);
/*!40000 ALTER TABLE `tingkat_kesulitan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'game_rambu_lalu_lintas'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 21:27:25

COMMIT;
