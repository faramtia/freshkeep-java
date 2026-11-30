package com.freshkeep.service;

import com.freshkeep.model.Produk;
import com.freshkeep.repository.ProdukRepository;

import java.sql.SQLException;
import java.util.List;

/** Lapisan aturan bisnis untuk pengelolaan data produk. */
public class ProdukService {

    private final ProdukRepository repository;

    public ProdukService(ProdukRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                "ProdukRepository tidak boleh null."
            );
        }
        this.repository = repository;
    }

    public void tambahProduk(Produk produk) throws SQLException {
        validasi(produk);
        repository.simpan(produk);
    }

    public List<Produk> lihatSemuaProduk() throws SQLException {
        return repository.cariSemua();
    }

    public void ubahProduk(Produk produk) throws SQLException {
        if (produk == null || produk.getId() <= 0) {
            throw new IllegalArgumentException(
                "Produk dan ID produk yang valid wajib diisi."
            );
        }
        validasi(produk);
        repository.ubah(produk);
    }

    public void hapusProduk(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID produk harus lebih dari nol."
            );
        }
        repository.hapus(id);
    }

    private void validasi(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException(
                "Data produk wajib diisi."
            );
        }
    }
}
