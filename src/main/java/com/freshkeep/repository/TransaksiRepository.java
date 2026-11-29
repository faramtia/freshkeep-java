package com.freshkeep.repository;

import com.freshkeep.model.TransaksiStok;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak penyimpanan riwayat transaksi stok (barang masuk dan keluar).
 *
 * PILAR OOP: ABSTRACTION, sama seperti BatchRepository. Riwayat bersifat catat-saja:
 * tidak ada method ubah atau hapus karena catatan riwayat tidak boleh diedit.
 */
public interface TransaksiRepository {

    /** Menyimpan catatan baru dan mengisi ID-nya (lewat transaksi.setId) dengan ID dari database. */
    void simpan(TransaksiStok transaksi) throws SQLException;

    /** Seluruh riwayat, yang terbaru di urutan pertama. */
    List<TransaksiStok> cariSemua() throws SQLException;

    /** Riwayat satu produk saja, yang terbaru di urutan pertama. */
    List<TransaksiStok> cariBerdasarkanProduk(int produkId) throws SQLException;
}
