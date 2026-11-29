package com.freshkeep.model;

import java.math.BigDecimal;
import java.util.Locale;

/** Representasi dasar produk toko kelontong. Stok dan kedaluwarsa dikelola per batch. */
public abstract class Produk {
    private int id;
    private String nama;
    private String kategori;
    private BigDecimal harga;
    private String satuan;
    private int stokMinimum;

    protected Produk(int id, String nama, String kategori, BigDecimal harga, String satuan, int stokMinimum) {
        setId(id);
        setNama(nama);
        setKategori(kategori);
        setHarga(harga);
        setSatuan(satuan);
        setStokMinimum(stokMinimum);
    }

    protected Produk(int id, String nama, String kategori, double harga, String satuan, int stokMinimum) {
        this(id, nama, kategori, BigDecimal.valueOf(harga), satuan, stokMinimum);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID produk tidak boleh negatif.");
        this.id = id;
    }

    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama produk wajib diisi.");
        this.nama = nama.trim();
    }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) {
        if (kategori == null) throw new IllegalArgumentException("Kategori wajib diisi.");
        String value = kategori.trim().toUpperCase(Locale.ROOT);
        if (!value.equals("MAKANAN") && !value.equals("MINUMAN") && !value.equals("NONMAKANAN")) {
            throw new IllegalArgumentException("Kategori harus MAKANAN, MINUMAN, atau NONMAKANAN.");
        }
        this.kategori = value;
    }

    public BigDecimal getHarga() { return harga; }
    public void setHarga(BigDecimal harga) {
        if (harga == null || harga.signum() < 0) throw new IllegalArgumentException("Harga tidak boleh kosong atau negatif.");
        this.harga = harga;
    }
    public void setHarga(double harga) { setHarga(BigDecimal.valueOf(harga)); }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) {
        if (satuan == null || satuan.isBlank()) throw new IllegalArgumentException("Satuan wajib diisi.");
        this.satuan = satuan.trim();
    }

    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) {
        if (stokMinimum < 0) throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        this.stokMinimum = stokMinimum;
    }

    public abstract String getInfoKhusus();
}
