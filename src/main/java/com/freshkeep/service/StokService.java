package com.freshkeep.service;

import com.freshkeep.model.BatchProduk;
import com.freshkeep.model.JenisTransaksi;
import com.freshkeep.model.TransaksiStok;
import com.freshkeep.repository.BatchRepository;
import com.freshkeep.repository.TransaksiRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Lapisan aturan bisnis untuk persediaan: mencatat barang masuk, mencatat barang keluar
 * dengan metode FEFO (First Expired, First Out), dan menghitung total stok.
 *
 * Tampilan (view) cukup memanggil class ini; tampilan tidak perlu tahu SQL, batch, maupun FEFO.
 *
 * Dua hal yang dijaga class ini:
 * 1. FEFO: barang yang kedaluwarsanya paling dekat dikeluarkan lebih dulu.
 * 2. Konsistensi: perubahan stok pada batch dan catatan riwayatnya selalu tersimpan bersama-sama
 *    (semua berhasil, atau semua dibatalkan) lewat transaksi database.
 */
public class StokService {

    /**
     * Potongan pekerjaan database yang dijalankan di dalam satu transaksi.
     * Interface kecil ini private karena hanya dipakai di dalam StokService.
     */
    @FunctionalInterface
    private interface AksiDatabase<T> {
        T jalankan() throws SQLException;
    }

    // Repository untuk data batch (stok per penerimaan barang).
    private final BatchRepository batchRepository;

    // Repository untuk riwayat barang masuk/keluar.
    private final TransaksiRepository transaksiRepository;

    // Koneksi yang SAMA dengan yang dipakai kedua repository di atas. Di sini hanya dipakai untuk
    // memulai, meng-commit, atau membatalkan (rollback) transaksi, bukan untuk menjalankan query.
    private final Connection connection;

    /**
     * @param batchRepository     penyimpanan batch (tidak boleh null)
     * @param transaksiRepository penyimpanan riwayat transaksi (tidak boleh null)
     * @param connection          koneksi yang dipakai bersama oleh kedua repository (tidak boleh null)
     */
    public StokService(BatchRepository batchRepository,
                       TransaksiRepository transaksiRepository,
                       Connection connection) {
        // Dependensi diberikan dari luar (bukan dibuat di sini), sehingga mudah diganti saat pengujian.
        if (batchRepository == null) {
            throw new IllegalArgumentException("BatchRepository tidak boleh null.");
        }
        if (transaksiRepository == null) {
            throw new IllegalArgumentException("TransaksiRepository tidak boleh null.");
        }
        if (connection == null) {
            throw new IllegalArgumentException("Connection tidak boleh null.");
        }
        this.batchRepository = batchRepository;
        this.transaksiRepository = transaksiRepository;
        this.connection = connection;
    }
    

    public List<BatchProduk> lihatSemuaBatch() throws SQLException {
        return batchRepository.cariSemua();
    }


    // =====================================================================
    // BARANG MASUK
    // =====================================================================

    /**
     * Mencatat barang masuk: membuat batch baru dan satu catatan riwayat MASUK.
     * Barang yang sama diterima lagi di lain waktu menjadi batch baru, bukan menambah batch lama,
     * karena tanggal kedaluwarsanya bisa berbeda.
     *
     * @param produkId           ID produk yang diterima
     * @param jumlah             banyaknya barang yang diterima (harus lebih dari 0)
     * @param tanggalMasuk       tanggal barang diterima
     * @param tanggalKedaluwarsa tanggal kedaluwarsa, atau null jika produk tidak punya masa berlaku
     * @param userId             ID pengguna yang mencatat
     * @return batch baru yang sudah tersimpan (ID-nya sudah terisi)
     */
    public BatchProduk catatBarangMasuk(int produkId, int jumlah, LocalDate tanggalMasuk,
                                        LocalDate tanggalKedaluwarsa, int userId) throws SQLException {
        // Validasi input DULU, sebelum menyentuh database, supaya input salah tidak sempat memulai transaksi.
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang masuk harus lebih dari nol.");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("ID pengguna harus lebih dari nol.");
        }

        // Objek BatchProduk memvalidasi sisanya (produkId, tanggal masuk, tanggal kedaluwarsa).
        // ID 0 = belum disimpan; stok awal = jumlah yang diterima.
        BatchProduk batch = new BatchProduk(0, produkId, jumlah, tanggalMasuk, tanggalKedaluwarsa);

        // Simpan batch dan riwayatnya dalam satu transaksi.
        return dalamTransaksi(() -> {
            // 1. Simpan batch; setelah baris ini batch.getId() sudah terisi dari database.
            batchRepository.simpan(batch);

            // 2. Catat riwayatnya. Harus setelah langkah 1 karena butuh ID batch.
            transaksiRepository.simpan(new TransaksiStok(
                    0, produkId, batch.getId(), userId,
                    JenisTransaksi.MASUK, jumlah, LocalDateTime.now()));

            return batch;
        });
    }

    /** Versi singkat: tanggal masuk otomatis hari ini. */
    public BatchProduk catatBarangMasuk(int produkId, int jumlah,
                                        LocalDate tanggalKedaluwarsa, int userId) throws SQLException {
        return catatBarangMasuk(produkId, jumlah, LocalDate.now(), tanggalKedaluwarsa, userId);
    }

    // =====================================================================
    // BARANG KELUAR (FEFO)
    // =====================================================================

    /**
     * Mencatat barang keluar dengan metode FEFO. Stok diambil dari batch yang kedaluwarsanya paling
     * dekat; jika stok batch itu tidak cukup, sisanya diambil dari batch berikutnya.
     * Setiap batch yang terpakai menghasilkan satu catatan riwayat KELUAR.
     *
     * Contoh: batch A (kedaluwarsa 20 Des, stok 10) dan batch B (kedaluwarsa 15 Jan, stok 50).
     * Keluar 15 bungkus: A diambil 10 (jadi habis), B diambil 5. Hasilnya dua catatan riwayat.
     *
     * @param produkId ID produk yang keluar
     * @param jumlah   banyaknya barang yang keluar (harus lebih dari 0)
     * @param userId   ID pengguna yang mencatat
     * @return catatan riwayat yang dibuat, urut dari batch pertama yang terpakai
     * @throws IllegalStateException jika total stok produk tidak cukup (tidak ada yang berubah)
     */
    public List<TransaksiStok> catatBarangKeluar(int produkId, int jumlah, int userId) throws SQLException {
        // Validasi input DULU, sebelum menyentuh database.
        if (produkId <= 0) {
            throw new IllegalArgumentException("ID produk harus lebih dari nol.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang keluar harus lebih dari nol.");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("ID pengguna harus lebih dari nol.");
        }

        return dalamTransaksi(() -> {
            // 1. Ambil batch produk yang masih punya stok, lalu urutkan secara FEFO.
            //    Catatan: jika aplikasi dipakai banyak pengguna bersamaan, query di repository
            //    bisa ditambah "FOR UPDATE" agar batch yang sedang diproses terkunci.
            List<BatchProduk> antrean = urutkanFefo(ambilBatchBerstok(produkId));

            // 2. Pastikan total stok cukup SEBELUM mengubah apa pun, supaya tidak ada pengurangan setengah jalan.
            int total = jumlahkanStok(antrean);
            if (total < jumlah) {
                throw new IllegalStateException(
                        "Stok tidak cukup: tersedia " + total + ", diminta " + jumlah + ".");
            }

            // 3. Ambil dari batch pertama, lalu batch berikutnya, sampai kebutuhan terpenuhi.
            List<TransaksiStok> riwayat = new ArrayList<>();
            int sisaKebutuhan = jumlah;
            LocalDateTime waktu = LocalDateTime.now(); // satu waktu yang sama untuk seluruh pengeluaran ini

            for (BatchProduk batch : antrean) {
                // Kebutuhan sudah terpenuhi, tidak perlu memeriksa batch lainnya.
                if (sisaKebutuhan == 0) {
                    break;
                }

                // Ambil sebanyak yang dibutuhkan, tetapi tidak boleh lebih dari stok batch ini.
                int diambil = Math.min(sisaKebutuhan, batch.getStok());

                // kurangiStok() menjaga agar stok batch tidak pernah negatif (encapsulation di BatchProduk).
                batch.kurangiStok(diambil);
                batchRepository.ubah(batch); // simpan stok baru ke database

                // Catat riwayat untuk batch ini.
                TransaksiStok catatan = new TransaksiStok(
                        0, produkId, batch.getId(), userId,
                        JenisTransaksi.KELUAR, diambil, waktu);
                transaksiRepository.simpan(catatan);
                riwayat.add(catatan);

                sisaKebutuhan -= diambil;
            }

            return riwayat;
        });
    }

    // =====================================================================
    // INFORMASI STOK
    // =====================================================================

    /**
     * Total stok satu produk = jumlah stok seluruh batch-nya.
     * Total tidak disimpan di database, selalu dihitung dari batch agar tidak bisa tidak sinkron.
     */
    public int hitungTotalStok(int produkId) throws SQLException {
        return jumlahkanStok(batchRepository.cariBatchPerProduk(produkId));
    }

    /** Semua batch satu produk (termasuk yang habis), urut FEFO, untuk ditampilkan di antarmuka. */
    public List<BatchProduk> lihatBatchProduk(int produkId) throws SQLException {
        return urutkanFefo(batchRepository.cariBatchPerProduk(produkId));
    }

    /** Seluruh riwayat barang masuk dan keluar, yang terbaru di urutan pertama. */
    public List<TransaksiStok> lihatRiwayatTransaksi() throws SQLException {
        return transaksiRepository.cariSemua();
    }

    /** Riwayat satu produk saja, yang terbaru di urutan pertama. */
    public List<TransaksiStok> lihatRiwayatTransaksi(int produkId) throws SQLException {
        return transaksiRepository.cariBerdasarkanProduk(produkId);
    }

    // =====================================================================
    // Method bantu (private)
    // =====================================================================

    /**
     * Menjalankan pekerjaan database sebagai satu transaksi: jika semuanya berhasil, perubahan di-commit;
     * jika ada yang gagal (error database atau aturan bisnis dilanggar), semua perubahan dibatalkan (rollback).
     * Tanpa ini, pengeluaran yang melibatkan dua batch bisa berhenti di tengah dan membuat stok dan riwayat tidak cocok.
     */
    private <T> T dalamTransaksi(AksiDatabase<T> aksi) throws SQLException {
        // Simpan pengaturan lama agar bisa dikembalikan setelah selesai.
        boolean autoCommitAwal = connection.getAutoCommit();

        // Matikan auto-commit: perubahan baru permanen saat commit() dipanggil.
        connection.setAutoCommit(false);
        try {
            T hasil = aksi.jalankan();
            connection.commit(); // semua langkah berhasil, simpan permanen
            return hasil;
        } catch (SQLException | RuntimeException e) {
            connection.rollback(); // ada yang gagal, batalkan semua perubahan
            throw e; // lempar lagi agar pemanggil (tampilan) bisa menampilkan pesannya
        } finally {
            // Apa pun hasilnya, kembalikan pengaturan koneksi seperti semula.
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    /** Mengambil hanya batch yang masih punya stok (batch yang sudah habis tidak perlu diproses). */
    private List<BatchProduk> ambilBatchBerstok(int produkId) throws SQLException {
        List<BatchProduk> berstok = new ArrayList<>();
        for (BatchProduk batch : batchRepository.cariBatchPerProduk(produkId)) {
            if (!batch.isHabis()) {
                berstok.add(batch);
            }
        }
        return berstok;
    }

    /**
     * Mengurutkan batch secara FEFO. Aturan ini sengaja ditulis di Java (bukan hanya di SQL)
     * supaya jelas terlihat dan tetap benar walaupun repository mengembalikan urutan berbeda.
     * Urutan: kedaluwarsa paling dekat dulu; tanpa tanggal kedaluwarsa paling akhir;
     * jika sama, yang masuk lebih dulu; jika masih sama, ID terkecil.
     */
    private List<BatchProduk> urutkanFefo(List<BatchProduk> daftar) {
        // Salin dulu agar daftar asli milik pemanggil tidak ikut berubah urutannya.
        List<BatchProduk> hasil = new ArrayList<>(daftar);
        hasil.sort(Comparator
                // nullsLast: batch tanpa tanggal kedaluwarsa (null) ditaruh paling belakang.
                .comparing(BatchProduk::getTanggalKedaluwarsa,
                        Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
                .thenComparing(BatchProduk::getTanggalMasuk)
                .thenComparingInt(BatchProduk::getId));
        return hasil;
    }

    /** Menjumlahkan stok dari sekumpulan batch. */
    private int jumlahkanStok(List<BatchProduk> daftar) {
        int total = 0;
        for (BatchProduk batch : daftar) {
            total += batch.getStok();
        }
        return total;
    }
}
