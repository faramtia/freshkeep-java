package com.freshkeep;

import com.freshkeep.model.BatchProduk;
import com.freshkeep.model.JenisTransaksi;
import com.freshkeep.model.TransaksiStok;
import com.freshkeep.repository.BatchRepository;
import com.freshkeep.repository.TransaksiRepository;
import com.freshkeep.service.StokService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Menguji StokService tanpa MySQL: repository dan Connection diganti objek palsu di memori.
 * Ini bisa dilakukan karena StokService hanya mengenal interface (ABSTRACTION), bukan MySQL.
 */
class StokServiceTest {

    // Tanggal tetap supaya hasil tes selalu sama.
    private static final LocalDate DES_20 = LocalDate.of(2026, 12, 20);
    private static final LocalDate JAN_15 = LocalDate.of(2027, 1, 15);
    private static final LocalDate MASUK = LocalDate.of(2026, 11, 20);

    private static final int PRODUK = 1;
    private static final int USER = 7;

    private BatchRepositoryPalsu batchRepo;
    private TransaksiRepositoryPalsu transaksiRepo;
    private CatatanKoneksi koneksiCatatan;
    private StokService service;

    // Dijalankan sebelum setiap tes: mulai dari kondisi bersih.
    @BeforeEach
    void siapkan() {
        batchRepo = new BatchRepositoryPalsu();
        transaksiRepo = new TransaksiRepositoryPalsu();
        koneksiCatatan = new CatatanKoneksi();
        service = new StokService(batchRepo, transaksiRepo, buatKoneksiPalsu(koneksiCatatan));
    }

    // ---------------------------------------------------------------------
    // Barang masuk
    // ---------------------------------------------------------------------

    @Test
    void barangMasukMembuatBatchBaruDanCatatanRiwayat() throws SQLException {
        BatchProduk batch = service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);

        // Batch tersimpan dan ID-nya terisi.
        assertTrue(batch.getId() > 0);
        assertEquals(10, batch.getStok());
        assertEquals(10, service.hitungTotalStok(PRODUK));

        // Satu catatan riwayat MASUK mengacu ke batch itu.
        List<TransaksiStok> riwayat = service.lihatRiwayatTransaksi();
        assertEquals(1, riwayat.size());
        assertEquals(JenisTransaksi.MASUK, riwayat.get(0).getJenis());
        assertEquals(10, riwayat.get(0).getJumlah());
        assertEquals(batch.getId(), riwayat.get(0).getBatchId());
        assertEquals(USER, riwayat.get(0).getUserId());
    }

    @Test
    void contohResume_duaBatchProdukSamaTotalStok60() throws SQLException {
        // Mi Instan Goreng: 10 bungkus (kedaluwarsa 20 Des) lalu 50 bungkus (kedaluwarsa 15 Jan).
        service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);
        service.catatBarangMasuk(PRODUK, 50, MASUK.plusDays(5), JAN_15, USER);

        assertEquals(2, service.lihatBatchProduk(PRODUK).size()); // dua batch berbeda
        assertEquals(60, service.hitungTotalStok(PRODUK));        // total stok produk
    }

    @Test
    void barangMasukDenganInputTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(PRODUK, 0, MASUK, DES_20, USER));
        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(PRODUK, -5, MASUK, DES_20, USER));
        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(0, 10, MASUK, DES_20, USER));
        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(PRODUK, 10, null, DES_20, USER));
        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(PRODUK, 10, MASUK, MASUK.minusDays(1), USER));

        // Input yang salah ditolak sebelum menyentuh database: tidak ada transaksi yang dimulai.
        assertEquals(0, batchRepo.data.size());
        assertEquals(0, koneksiCatatan.commit + koneksiCatatan.rollback);
    }

    @Test
    void barangMasukDilakukanDalamSatuTransaksiYangDicommit() throws SQLException {
        service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);

        assertEquals(1, koneksiCatatan.commit);
        assertEquals(0, koneksiCatatan.rollback);
        assertTrue(koneksiCatatan.autoCommit); // pengaturan koneksi dikembalikan seperti semula
    }

    // ---------------------------------------------------------------------
    // Barang keluar (FEFO)
    // ---------------------------------------------------------------------

    @Test
    void barangKeluarMengambilDariBatchKedaluwarsaTerdekatDulu() throws SQLException {
        // Sengaja dimasukkan batch yang kedaluwarsanya LEBIH LAMA lebih dulu, untuk membuktikan
        // bahwa yang menentukan urutan adalah tanggal kedaluwarsa, bukan urutan pemasukan.
        BatchProduk batchJan = service.catatBarangMasuk(PRODUK, 50, MASUK, JAN_15, USER);
        BatchProduk batchDes = service.catatBarangMasuk(PRODUK, 10, MASUK.plusDays(5), DES_20, USER);

        List<TransaksiStok> hasil = service.catatBarangKeluar(PRODUK, 4, USER);

        assertEquals(1, hasil.size());
        assertEquals(batchDes.getId(), hasil.get(0).getBatchId()); // batch 20 Des yang terpakai
        assertEquals(6, batchDes.getStok());
        assertEquals(50, batchJan.getStok());                      // batch 15 Jan tidak tersentuh
    }

    @Test
    void barangKeluarMelebihiSatuBatchDiambilDariBatchBerikutnya() throws SQLException {
        BatchProduk batchDes = service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);
        BatchProduk batchJan = service.catatBarangMasuk(PRODUK, 50, MASUK.plusDays(5), JAN_15, USER);

        // Keluar 15: batch 20 Des habis (10), sisanya 5 diambil dari batch 15 Jan.
        List<TransaksiStok> hasil = service.catatBarangKeluar(PRODUK, 15, USER);

        assertEquals(2, hasil.size()); // satu catatan riwayat per batch yang terpakai
        assertEquals(batchDes.getId(), hasil.get(0).getBatchId());
        assertEquals(10, hasil.get(0).getJumlah());
        assertEquals(batchJan.getId(), hasil.get(1).getBatchId());
        assertEquals(5, hasil.get(1).getJumlah());
        assertEquals(JenisTransaksi.KELUAR, hasil.get(0).getJenis());

        assertEquals(0, batchDes.getStok());
        assertEquals(45, batchJan.getStok());
        assertEquals(45, service.hitungTotalStok(PRODUK));
    }

    @Test
    void batchTanpaTanggalKedaluwarsaDiambilPalingAkhir() throws SQLException {
        // Batch tanpa kedaluwarsa dimasukkan lebih dulu, tetapi tetap harus diambil paling akhir.
        BatchProduk tanpaTanggal = service.catatBarangMasuk(PRODUK, 5, MASUK, null, USER);
        BatchProduk denganTanggal = service.catatBarangMasuk(PRODUK, 5, MASUK, JAN_15, USER);

        service.catatBarangKeluar(PRODUK, 3, USER);

        assertEquals(2, denganTanggal.getStok()); // yang punya tanggal terpakai dulu
        assertEquals(5, tanpaTanggal.getStok());
    }

    @Test
    void batchYangSudahHabisDilewati() throws SQLException {
        BatchProduk batchDes = service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);
        BatchProduk batchJan = service.catatBarangMasuk(PRODUK, 50, MASUK, JAN_15, USER);
        service.catatBarangKeluar(PRODUK, 10, USER); // batch 20 Des habis

        List<TransaksiStok> hasil = service.catatBarangKeluar(PRODUK, 5, USER);

        assertEquals(1, hasil.size());
        assertEquals(batchJan.getId(), hasil.get(0).getBatchId()); // batch habis tidak dipakai lagi
        assertEquals(0, batchDes.getStok());
        assertEquals(45, batchJan.getStok());
    }

    @Test
    void barangKeluarSamaDenganTotalStokMenghabiskanSemuaBatch() throws SQLException {
        service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);
        service.catatBarangMasuk(PRODUK, 50, MASUK, JAN_15, USER);

        service.catatBarangKeluar(PRODUK, 60, USER);

        assertEquals(0, service.hitungTotalStok(PRODUK));
    }

    @Test
    void stokTidakCukupDitolakDanTidakAdaYangBerubah() throws SQLException {
        service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);
        int jumlahRiwayatSebelum = service.lihatRiwayatTransaksi().size();

        assertThrows(IllegalStateException.class, () -> service.catatBarangKeluar(PRODUK, 11, USER));

        // Stok dan riwayat tetap seperti semula.
        assertEquals(10, service.hitungTotalStok(PRODUK));
        assertEquals(jumlahRiwayatSebelum, service.lihatRiwayatTransaksi().size());
    }

    @Test
    void produkYangBelumPunyaStokDitolak() {
        assertThrows(IllegalStateException.class, () -> service.catatBarangKeluar(99, 1, USER));
    }

    @Test
    void barangKeluarDenganInputTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.catatBarangKeluar(PRODUK, 0, USER));
        assertThrows(IllegalArgumentException.class, () -> service.catatBarangKeluar(PRODUK, -1, USER));
        assertThrows(IllegalArgumentException.class, () -> service.catatBarangKeluar(PRODUK, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> service.catatBarangKeluar(0, 1, USER));
    }

    @Test
    void stokProdukLainTidakIkutBerkurang() throws SQLException {
        service.catatBarangMasuk(1, 10, MASUK, DES_20, USER);
        BatchProduk batchProdukDua = service.catatBarangMasuk(2, 10, MASUK, DES_20, USER);

        service.catatBarangKeluar(1, 10, USER);

        assertEquals(0, service.hitungTotalStok(1));
        assertEquals(10, service.hitungTotalStok(2));
        assertEquals(10, batchProdukDua.getStok());
    }

    // ---------------------------------------------------------------------
    // Transaksi database (atomik)
    // ---------------------------------------------------------------------

    @Test
    void jikaPenyimpananRiwayatGagalTransaksiDibatalkan() throws SQLException {
        service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);
        int commitSebelum = koneksiCatatan.commit;

        // Simulasikan database gagal saat menyimpan riwayat.
        transaksiRepo.gagalSaatSimpan = true;
        assertThrows(SQLException.class, () -> service.catatBarangKeluar(PRODUK, 5, USER));

        // Transaksi dibatalkan (rollback), tidak ada commit tambahan, dan koneksi dikembalikan seperti semula.
        assertEquals(1, koneksiCatatan.rollback);
        assertEquals(commitSebelum, koneksiCatatan.commit);
        assertTrue(koneksiCatatan.autoCommit);
    }

    @Test
    void stokTidakCukupJugaMembatalkanTransaksi() throws SQLException {
        service.catatBarangMasuk(PRODUK, 10, MASUK, DES_20, USER);

        assertThrows(IllegalStateException.class, () -> service.catatBarangKeluar(PRODUK, 99, USER));

        assertEquals(1, koneksiCatatan.rollback);
    }

    // ---------------------------------------------------------------------
    // Riwayat
    // ---------------------------------------------------------------------

    @Test
    void riwayatBisaDifilterPerProduk() throws SQLException {
        service.catatBarangMasuk(1, 10, MASUK, DES_20, USER);
        service.catatBarangMasuk(2, 20, MASUK, DES_20, USER);
        service.catatBarangKeluar(1, 3, USER);

        assertEquals(3, service.lihatRiwayatTransaksi().size());
        assertEquals(2, service.lihatRiwayatTransaksi(1).size()); // 1 masuk + 1 keluar
        assertEquals(1, service.lihatRiwayatTransaksi(2).size());
    }

    // ---------------------------------------------------------------------
    // Pembuatan service
    // ---------------------------------------------------------------------

    @Test
    void dependensiNullDitolak() {
        Connection koneksi = buatKoneksiPalsu(new CatatanKoneksi());
        assertThrows(IllegalArgumentException.class,
                () -> new StokService(null, transaksiRepo, koneksi));
        assertThrows(IllegalArgumentException.class,
                () -> new StokService(batchRepo, null, koneksi));
        assertThrows(IllegalArgumentException.class,
                () -> new StokService(batchRepo, transaksiRepo, null));
    }

    // =====================================================================
    // Objek palsu (pengganti MySQL untuk pengujian)
    // =====================================================================

    /** Repository batch di memori. Sengaja mengembalikan batch TANPA diurutkan FEFO. */
    private static class BatchRepositoryPalsu implements BatchRepository {
        private final List<BatchProduk> data = new ArrayList<>();
        private int idBerikut = 1;

        @Override
        public void simpan(BatchProduk batch) {
            batch.setId(idBerikut++); // meniru AUTO_INCREMENT
            data.add(batch);
        }

        @Override
        public List<BatchProduk> cariBatchPerProduk(int produkId) {
            List<BatchProduk> hasil = new ArrayList<>();
            for (BatchProduk batch : data) {
                if (batch.getProdukId() == produkId) {
                    hasil.add(batch); // urutan pemasukan, bukan urutan FEFO
                }
            }
            return hasil;
        }

        @Override
        public List<BatchProduk> cariSemua() {
            return new ArrayList<>(data);
        }

        @Override
        public void ubah(BatchProduk batch) {
            // Objek di memori sudah berubah sendiri, jadi cukup memastikan ID-nya memang ada.
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).getId() == batch.getId()) {
                    data.set(i, batch);
                    return;
                }
            }
            throw new IllegalStateException("Batch tidak ditemukan: " + batch.getId());
        }
    }

    /** Repository riwayat di memori; bisa diatur agar gagal untuk menguji rollback. */
    private static class TransaksiRepositoryPalsu implements TransaksiRepository {
        private final List<TransaksiStok> data = new ArrayList<>();
        private int idBerikut = 1;
        private boolean gagalSaatSimpan = false;

        @Override
        public void simpan(TransaksiStok transaksi) throws SQLException {
            if (gagalSaatSimpan) {
                throw new SQLException("Simulasi: database gagal menyimpan riwayat.");
            }
            transaksi.setId(idBerikut++);
            data.add(transaksi);
        }

        @Override
        public List<TransaksiStok> cariSemua() {
            // Terbaru di urutan pertama, sama seperti repository MySQL.
            List<TransaksiStok> hasil = new ArrayList<>(data);
            java.util.Collections.reverse(hasil);
            return hasil;
        }

        @Override
        public List<TransaksiStok> cariBerdasarkanProduk(int produkId) {
            List<TransaksiStok> hasil = new ArrayList<>();
            for (TransaksiStok transaksi : cariSemua()) {
                if (transaksi.getProdukId() == produkId) {
                    hasil.add(transaksi);
                }
            }
            return hasil;
        }
    }

    /** Mencatat apa yang terjadi pada koneksi palsu. */
    private static class CatatanKoneksi {
        private int commit = 0;
        private int rollback = 0;
        private boolean autoCommit = true;
    }

    /**
     * Membuat objek Connection palsu: hanya commit, rollback, dan pengaturan auto-commit yang dicatat,
     * method lain tidak melakukan apa-apa. Memakai Proxy bawaan Java agar tidak perlu library tambahan.
     */
    private static Connection buatKoneksiPalsu(CatatanKoneksi catatan) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commit":
                            catatan.commit++;
                            return null;
                        case "rollback":
                            catatan.rollback++;
                            return null;
                        case "setAutoCommit":
                            catatan.autoCommit = (Boolean) args[0];
                            return null;
                        case "getAutoCommit":
                            return catatan.autoCommit;
                        default:
                            return null;
                    }
                });
    }
}
