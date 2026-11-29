package com.freshkeep.repository;

import com.freshkeep.model.BatchProduk;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak penyimpanan data batch produk.
 *
 * PILAR OOP: ABSTRACTION. Interface hanya menyebut APA yang bisa dilakukan (simpan, cari, ubah),
 * bukan BAGAIMANA caranya. StokService hanya mengenal interface ini, sehingga cara penyimpanannya
 * bisa diganti (MySQL, atau repository palsu di memori untuk unit test) tanpa mengubah StokService.
 *
 * Repository hanya mengurus data. Aturan bisnis (misalnya FEFO) ada di StokService, bukan di sini.
 */
public interface BatchRepository {

    /** Menyimpan batch baru dan mengisi ID-nya (lewat batch.setId) dengan ID dari database. */
    void simpan(BatchProduk batch) throws SQLException;

    /**
     * Semua batch milik satu produk (termasuk yang stoknya sudah habis),
     * diurutkan berdasarkan kedaluwarsa terdekat; yang tanpa tanggal kedaluwarsa paling akhir.
     */
    List<BatchProduk> cariBatchPerProduk(int produkId) throws SQLException;

    /** Semua batch dari semua produk; dipakai untuk laporan dan pemantauan kedaluwarsa. */
    List<BatchProduk> cariSemua() throws SQLException;

    /** Menyimpan perubahan batch yang sudah ada (misalnya stok yang berkurang). */
    void ubah(BatchProduk batch) throws SQLException;
}
