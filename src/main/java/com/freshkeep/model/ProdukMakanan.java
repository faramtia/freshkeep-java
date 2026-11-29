package com.freshkeep.model;

import java.math.BigDecimal;

/** Jenis produk makanan. Tanggal kedaluwarsa dicatat pada BatchProduk, bukan di sini. */
public class ProdukMakanan extends Produk {
    public ProdukMakanan(int id, String nama, String kategori, BigDecimal harga, String satuan, int stokMinimum) {
        super(id, nama, kategori, harga, satuan, stokMinimum);
        if (!"MAKANAN".equals(getKategori())) throw new IllegalArgumentException("Kategori harus MAKANAN.");
    }
    public ProdukMakanan(int id, String nama, String kategori, double harga, String satuan, int stokMinimum) {
        this(id, nama, kategori, BigDecimal.valueOf(harga), satuan, stokMinimum);
    }
    @Override public String getInfoKhusus() { return "Produk makanan"; }
}
