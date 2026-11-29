package com.freshkeep.model;

import java.time.LocalDateTime;

/**
 * Satu catatan di riwayat stok: barang masuk atau barang keluar dari satu batch.
 *
 * Catatan riwayat tidak boleh diubah setelah dibuat (seperti struk), jadi class ini
 * sengaja TIDAK punya setter, kecuali setId() yang dipakai repository sekali saja
 * setelah database memberi ID. Ini penerapan ENCAPSULATION yang lebih ketat:
 * data hanya bisa diisi lewat constructor, dan constructor menolak nilai yang tidak valid.
 */
public class TransaksiStok {

    // ID catatan di database. Nilai 0 berarti belum disimpan.
    private int id;

    // Produk yang stoknya berubah.
    private final int produkId;

    // Batch yang stoknya berubah. Satu pengeluaran yang mengambil dari dua batch jadi dua catatan.
    private final int batchId;

    // Pengguna (pemilik/pegawai) yang mencatat transaksi ini.
    private final int userId;

    // MASUK atau KELUAR.
    private final JenisTransaksi jenis;

    // Banyaknya barang pada catatan ini; selalu positif, arah perubahan ditentukan oleh jenis.
    private final int jumlah;

    // Waktu transaksi dicatat.
    private final LocalDateTime tanggal;

    /**
     * Membuat catatan transaksi.
     *
     * @param id       ID catatan; pakai 0 untuk catatan baru yang belum disimpan
     * @param produkId ID produk (harus lebih dari 0)
     * @param batchId  ID batch (harus lebih dari 0, jadi batch harus disimpan lebih dulu)
     * @param userId   ID pengguna pencatat (harus lebih dari 0)
     * @param jenis    MASUK atau KELUAR (wajib)
     * @param jumlah   banyaknya barang (harus lebih dari 0)
     * @param tanggal  waktu transaksi (wajib)
     */
    public TransaksiStok(int id, int produkId, int batchId, int userId,
                         JenisTransaksi jenis, int jumlah, LocalDateTime tanggal) {
        // Semua validasi dikumpulkan di sini; kalau ada yang salah, objek tidak pernah terbentuk.
        if (id < 0) {
            throw new IllegalArgumentException("ID transaksi tidak boleh negatif.");
        }
        if (produkId <= 0) {
            throw new IllegalArgumentException("ID produk harus lebih dari nol.");
        }
        if (batchId <= 0) {
            throw new IllegalArgumentException("ID batch harus lebih dari nol.");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("ID pengguna harus lebih dari nol.");
        }
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis transaksi wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah transaksi harus lebih dari nol.");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Waktu transaksi wajib diisi.");
        }

        this.id = id;
        this.produkId = produkId;
        this.batchId = batchId;
        this.userId = userId;
        this.jenis = jenis;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }

    // ---------------------------------------------------------------------
    // Getter (tidak ada setter lain: riwayat tidak boleh diedit).
    // ---------------------------------------------------------------------

    public int getId() {
        return id;
    }

    public int getProdukId() {
        return produkId;
    }

    public int getBatchId() {
        return batchId;
    }

    public int getUserId() {
        return userId;
    }

    public JenisTransaksi getJenis() {
        return jenis;
    }

    public int getJumlah() {
        return jumlah;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    /** Dipanggil repository setelah INSERT berhasil, untuk mengisi ID yang dibuat database. */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID transaksi tidak boleh negatif.");
        }
        this.id = id;
    }

    @Override
    public String toString() {
        // Ringkas dan mudah dibaca saat debugging.
        return "TransaksiStok{id=" + id + ", " + jenis + " " + jumlah + ", produkId=" + produkId
                + ", batchId=" + batchId + ", userId=" + userId + ", " + tanggal + "}";
    }
}
