package com.freshkeep.model;

import java.math.BigDecimal;

/** Jenis produk nonmakanan seperti sabun, deterjen, dan perlengkapan rumah tangga. */
public class ProdukNonMakanan extends Produk {
    public ProdukNonMakanan(int id, String nama, String kategori, BigDecimal harga, String satuan, int stokMinimum) {
        super(id, nama, kategori, harga, satuan, stokMinimum);
        if (!"NONMAKANAN".equals(getKategori())) throw new IllegalArgumentException("Kategori harus NONMAKANAN.");
    }
    public ProdukNonMakanan(int id, String nama, String kategori, double harga, String satuan, int stokMinimum) {
        this(id, nama, kategori, BigDecimal.valueOf(harga), satuan, stokMinimum);
    }
    @Override public String getInfoKhusus() { return "Produk nonmakanan"; }
}
