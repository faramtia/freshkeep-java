package com.freshkeep;

import com.freshkeep.model.BatchProduk;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Menguji BatchProduk, terutama ENCAPSULATION: stok hanya bisa berubah lewat
 * tambahStok() dan kurangiStok(), dan tidak boleh pernah menjadi negatif.
 */
class BatchProdukTest {

    // Tanggal tetap supaya hasil tes selalu sama kapan pun dijalankan.
    private static final LocalDate MASUK = LocalDate.of(2026, 11, 20);
    private static final LocalDate KEDALUWARSA = LocalDate.of(2026, 12, 20);

    // Membuat batch standar untuk dipakai berulang: produk 1, stok 10.
    private BatchProduk batchStandar() {
        return new BatchProduk(1, 1, 10, MASUK, KEDALUWARSA);
    }

    @Test
    void batchBaruMenyimpanDataDenganBenar() {
        BatchProduk batch = batchStandar();

        assertEquals(1, batch.getId());
        assertEquals(1, batch.getProdukId());
        assertEquals(10, batch.getStok());
        assertEquals(MASUK, batch.getTanggalMasuk());
        assertEquals(KEDALUWARSA, batch.getTanggalKedaluwarsa());
        assertTrue(batch.punyaKedaluwarsa());
        assertFalse(batch.isHabis());
    }

    @Test
    void tambahStokMenambahJumlah() {
        BatchProduk batch = batchStandar();

        batch.tambahStok(5);

        assertEquals(15, batch.getStok());
    }

    @Test
    void kurangiStokMengurangiJumlah() {
        BatchProduk batch = batchStandar();

        batch.kurangiStok(4);

        assertEquals(6, batch.getStok());
    }

    @Test
    void kurangiSemuaStokMembuatBatchHabis() {
        BatchProduk batch = batchStandar();

        batch.kurangiStok(10); // tepat sama dengan stok: diperbolehkan

        assertEquals(0, batch.getStok());
        assertTrue(batch.isHabis());
    }

    @Test
    void kurangiStokMelebihiStokDitolakDanStokTidakBerubah() {
        BatchProduk batch = batchStandar();

        assertThrows(IllegalStateException.class, () -> batch.kurangiStok(11));

        // Validasi gagal tidak boleh mengubah data sama sekali.
        assertEquals(10, batch.getStok());
    }

    @Test
    void jumlahNolAtauNegatifDitolak() {
        BatchProduk batch = batchStandar();

        assertThrows(IllegalArgumentException.class, () -> batch.tambahStok(0));
        assertThrows(IllegalArgumentException.class, () -> batch.tambahStok(-3));
        assertThrows(IllegalArgumentException.class, () -> batch.kurangiStok(0));
        assertThrows(IllegalArgumentException.class, () -> batch.kurangiStok(-3));
        assertEquals(10, batch.getStok());
    }

    @Test
    void stokAwalNegatifDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchProduk(0, 1, -1, MASUK, KEDALUWARSA));
    }

    @Test
    void stokAwalNolDiperbolehkanUntukBatchYangSudahHabis() {
        BatchProduk batch = new BatchProduk(5, 1, 0, MASUK, KEDALUWARSA);

        assertTrue(batch.isHabis());
    }

    @Test
    void produkIdHarusPositif() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchProduk(0, 0, 10, MASUK, KEDALUWARSA));
    }

    @Test
    void idNegatifDitolakTetapiNolDiperbolehkan() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchProduk(-1, 1, 10, MASUK, KEDALUWARSA));

        // ID 0 = batch baru yang belum disimpan.
        assertEquals(0, new BatchProduk(0, 1, 10, MASUK, KEDALUWARSA).getId());
    }

    @Test
    void tanggalMasukWajibDiisi() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchProduk(0, 1, 10, null, KEDALUWARSA));
    }

    @Test
    void tanggalKedaluwarsaTidakBolehSebelumTanggalMasuk() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchProduk(0, 1, 10, MASUK, MASUK.minusDays(1)));
    }

    @Test
    void tanggalKedaluwarsaSamaDenganTanggalMasukDiperbolehkan() {
        BatchProduk batch = new BatchProduk(0, 1, 10, MASUK, MASUK);

        assertEquals(MASUK, batch.getTanggalKedaluwarsa());
    }

    @Test
    void batchBolehTanpaTanggalKedaluwarsa() {
        BatchProduk batch = new BatchProduk(0, 1, 10, MASUK, null);

        assertNull(batch.getTanggalKedaluwarsa());
        assertFalse(batch.punyaKedaluwarsa());
    }

    @Test
    void setTanggalMemvalidasiKeduaTanggalBersama() {
        BatchProduk batch = batchStandar();

        assertThrows(IllegalArgumentException.class,
                () -> batch.setTanggal(MASUK, MASUK.minusDays(5)));

        // Tanggal lama tetap utuh setelah perubahan yang ditolak.
        assertEquals(KEDALUWARSA, batch.getTanggalKedaluwarsa());
    }
}
