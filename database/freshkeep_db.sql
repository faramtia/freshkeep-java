-- FreshKeep: inventaris toko kelontong
-- Rancangan awal skema; sesuaikan dengan atribut class yang disepakati kelompok.

CREATE DATABASE IF NOT EXISTS freshkeep_db;

USE freshkeep_db;

-- Pengguna aplikasi (pemilik toko / pegawai)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,          -- simpan dalam bentuk hash, bukan teks biasa
    nama VARCHAR(100) NOT NULL,
    peran ENUM('PEMILIK', 'PEGAWAI') NOT NULL
);

-- Identitas produk (satu produk = satu baris, berapa pun jumlah batch-nya)
CREATE TABLE IF NOT EXISTS produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    kategori ENUM('MAKANAN', 'MINUMAN', 'NONMAKANAN') NOT NULL,  -- menentukan subclass Produk
    harga DECIMAL(12, 2) NOT NULL,
    satuan VARCHAR(20) NOT NULL,             -- contoh: bungkus, botol, pcs
    stok_minimum INT NOT NULL DEFAULT 0      -- batas untuk notifikasi stok menipis
);

-- Kelompok stok per penerimaan barang
CREATE TABLE IF NOT EXISTS batch_produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produk_id INT NOT NULL,
    stok INT NOT NULL,
    tanggal_masuk DATE NOT NULL,
    tanggal_kedaluwarsa DATE,                -- boleh kosong untuk produk tanpa masa berlaku
    FOREIGN KEY (produk_id) REFERENCES produk(id) ON DELETE CASCADE
);

-- Riwayat barang masuk dan keluar
CREATE TABLE IF NOT EXISTS transaksi_stok (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produk_id INT NOT NULL,
    batch_id INT NOT NULL,
    user_id INT,
    jenis ENUM('MASUK', 'KELUAR') NOT NULL,
    jumlah INT NOT NULL,
    tanggal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (produk_id) REFERENCES produk(id),
    FOREIGN KEY (batch_id) REFERENCES batch_produk(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);