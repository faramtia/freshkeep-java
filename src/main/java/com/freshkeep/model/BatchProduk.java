package com.freshkeep.model;

import java.time.LocalDate;

/**
 * Satu kelompok stok (batch) dari satu produk yang diterima pada waktu tertentu.
 *
 * Contoh: produk "Mi Instan Goreng" diterima 10 bungkus yang kedaluwarsa 20 Desember,
 * lalu beberapa hari kemudian diterima lagi 50 bungkus yang kedaluwarsa 15 Januari.
 * Produknya sama, tetapi disimpan sebagai dua BatchProduk berbeda.
 *
 * PILAR OOP YANG TERLIHAT DI SINI: ENCAPSULATION.
 * - Semua atribut private, tidak ada yang bisa diubah langsung dari luar class.
 * - Jumlah stok TIDAK punya setter. Stok hanya bisa berubah lewat tambahStok() dan
 *   kurangiStok(), dan keduanya menolak perubahan yang membuat stok menjadi negatif.
 */
public class BatchProduk {

    // ID batch di database. Nilai 0 berarti batch baru yang belum disimpan.
    private int id;

    // ID produk pemilik batch ini (mengacu ke tabel produk).
    private int produkId;

    // Jumlah stok yang masih tersisa di batch ini. Private dan tanpa setter (lihat komentar kelas).
    private int stok;

    // Tanggal barang ini diterima toko.
    private LocalDate tanggalMasuk;

    // Tanggal kedaluwarsa batch. Boleh null untuk produk yang tidak punya masa berlaku.
    private LocalDate tanggalKedaluwarsa;

    /**
     * Membuat objek batch.
     *
     * @param id                 ID batch; pakai 0 untuk batch baru yang belum disimpan
     * @param produkId           ID produk pemilik batch (harus lebih dari 0)
     * @param stok               stok awal; boleh 0 karena batch yang sudah habis tetap bisa dibaca dari database
     * @param tanggalMasuk       tanggal penerimaan barang (wajib)
     * @param tanggalKedaluwarsa tanggal kedaluwarsa, atau null jika produk tidak punya masa berlaku
     */
    public BatchProduk(int id, int produkId, int stok, LocalDate tanggalMasuk, LocalDate tanggalKedaluwarsa) {
        // Setiap nilai divalidasi lewat setter-nya, jadi aturan validasi cukup ditulis satu kali.
        setId(id);
        setProdukId(produkId);

        // Stok awal divalidasi di sini karena stok sengaja tidak punya setter publik.
        if (stok < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh negatif.");
        }
        this.stok = stok;

        // Kedua tanggal divalidasi bersama karena saling berkaitan.
        setTanggal(tanggalMasuk, tanggalKedaluwarsa);
    }

    // ---------------------------------------------------------------------
    // Getter: hanya membaca nilai, tidak mengubah apa pun.
    // ---------------------------------------------------------------------

    public int getId() {
        return id;
    }

    public int getProdukId() {
        return produkId;
    }

    public int getStok() {
        return stok;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }

    // ---------------------------------------------------------------------
    // Setter dengan validasi (data tidak valid ditolak, objek tidak pernah rusak).
    // ---------------------------------------------------------------------

    /** Dipanggil repository setelah INSERT berhasil, untuk mengisi ID yang dibuat database. */
    public void setId(int id) {
        // ID negatif tidak masuk akal; 0 diperbolehkan untuk batch yang belum disimpan.
        if (id < 0) {
            throw new IllegalArgumentException("ID batch tidak boleh negatif.");
        }
        this.id = id;
    }

    public void setProdukId(int produkId) {
        // Setiap batch harus milik produk yang nyata, jadi ID-nya wajib positif.
        if (produkId <= 0) {
            throw new IllegalArgumentException("ID produk harus lebih dari nol.");
        }
        this.produkId = produkId;
    }

    /**
     * Mengatur tanggal masuk dan tanggal kedaluwarsa sekaligus.
     * Keduanya dicek bersama supaya aturan "kedaluwarsa tidak boleh sebelum tanggal masuk" selalu terjaga.
     */
    public void setTanggal(LocalDate tanggalMasuk, LocalDate tanggalKedaluwarsa) {
        // Tanggal masuk wajib ada (kolom tanggal_masuk di database NOT NULL).
        if (tanggalMasuk == null) {
            throw new IllegalArgumentException("Tanggal masuk wajib diisi.");
        }
        // Tanggal kedaluwarsa boleh null; kalau ada, tidak boleh lebih awal dari tanggal masuk.
        if (tanggalKedaluwarsa != null && tanggalKedaluwarsa.isBefore(tanggalMasuk)) {
            throw new IllegalArgumentException("Tanggal kedaluwarsa tidak boleh sebelum tanggal masuk.");
        }
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    // ---------------------------------------------------------------------
    // Satu-satunya cara mengubah stok.
    // ---------------------------------------------------------------------

    /**
     * Menambah stok batch ini.
     *
     * @param jumlah banyaknya barang yang ditambahkan (harus lebih dari 0)
     */
    public void tambahStok(int jumlah) {
        // Menambah 0 atau angka negatif tidak masuk akal (angka negatif sama dengan mengurangi).
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari nol.");
        }
        this.stok += jumlah;
    }

    /**
     * Mengurangi stok batch ini.
     *
     * @param jumlah banyaknya barang yang dikurangi (harus lebih dari 0 dan tidak melebihi stok)
     */
    public void kurangiStok(int jumlah) {
        // Pengurangan 0 atau negatif ditolak, sama seperti pada tambahStok().
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari nol.");
        }
        // Inilah validasi inti encapsulation di class ini: stok tidak boleh menjadi negatif.
        if (jumlah > stok) {
            throw new IllegalStateException(
                    "Stok batch tidak cukup: tersedia " + stok + ", diminta " + jumlah + ".");
        }
        this.stok -= jumlah;
    }

    // ---------------------------------------------------------------------
    // Method bantu agar kode lain lebih mudah dibaca.
    // ---------------------------------------------------------------------

    /** True jika stok batch sudah habis. */
    public boolean isHabis() {
        return stok == 0;
    }

    /** True jika batch ini punya tanggal kedaluwarsa (tidak semua produk punya masa berlaku). */
    public boolean punyaKedaluwarsa() {
        return tanggalKedaluwarsa != null;
    }

    @Override
    public String toString() {
        // Ringkas dan mudah dibaca saat debugging atau dicetak ke konsol.
        return "BatchProduk{id=" + id + ", produkId=" + produkId + ", stok=" + stok
                + ", masuk=" + tanggalMasuk + ", kedaluwarsa=" + tanggalKedaluwarsa + "}";
    }
}
