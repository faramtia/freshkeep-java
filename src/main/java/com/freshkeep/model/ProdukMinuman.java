package com.freshkeep.model;

import java.math.BigDecimal;

/** Jenis produk minuman. Detail stok dan kedaluwarsa disimpan per batch. */
public class ProdukMinuman extends Produk {
    public ProdukMinuman(int id, String nama, String kategori, BigDecimal harga, String satuan, int stokMinimum) {
        super(id, nama, kategori, harga, satuan, stokMinimum);
        if (!"MINUMAN".equals(getKategori())) throw new IllegalArgumentException("Kategori harus MINUMAN.");
    }
    public ProdukMinuman(int id, String nama, String kategori, double harga, String satuan, int stokMinimum) {
        this(id, nama, kategori, BigDecimal.valueOf(harga), satuan, stokMinimum);
    }
    @Override public String getInfoKhusus() { return "Produk minuman"; }
}
