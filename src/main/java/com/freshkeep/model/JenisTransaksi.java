package com.freshkeep.model;

/**
 * Jenis catatan pada riwayat stok: barang masuk atau barang keluar.
 *
 * Memakai enum (bukan String) supaya pilihan nilainya terbatas dan tidak bisa salah ketik
 * (misalnya "masuk", "Masuk ", "MSK"). Nama konstantanya sengaja sama persis dengan nilai
 * ENUM('MASUK', 'KELUAR') pada kolom "jenis" di tabel transaksi_stok, sehingga untuk
 * menyimpan ke database cukup memakai name() dan untuk membaca cukup memakai valueOf().
 */
public enum JenisTransaksi {

    // Penambahan stok: barang diterima dari pembelian atau pengiriman (membuat batch baru).
    MASUK("Barang Masuk"),

    // Pengurangan stok: barang terjual atau dikeluarkan (mengurangi batch dengan aturan FEFO).
    KELUAR("Barang Keluar");

    // Teks yang enak dibaca manusia, dipakai antarmuka (tabel, laporan, dll).
    private final String label;

    // Constructor enum selalu private secara otomatis; dipanggil sekali untuk tiap konstanta di atas.
    JenisTransaksi(String label) {
        this.label = label;
    }

    /** Teks untuk ditampilkan di layar. Untuk database, pakai name(), bukan getLabel(). */
    public String getLabel() {
        return label;
    }
}
