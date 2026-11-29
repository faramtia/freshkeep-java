package com.freshkeep.repository;

import com.freshkeep.model.BatchProduk;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi BatchRepository memakai MySQL lewat JDBC.
 * Semua query SQL untuk tabel batch_produk ada di class ini saja.
 * Connection diberikan dari luar (sama seperti MySQLProdukRepository).
 */
public class MySQLBatchRepository implements BatchRepository {

    // Pengurutan FEFO di sisi SQL. "tanggal_kedaluwarsa IS NULL" bernilai 1 untuk batch tanpa tanggal,
    // jadi batch tanpa tanggal ditaruh PALING AKHIR (tanpa ini, MySQL menaruh NULL paling awal).
    // Jika tanggal kedaluwarsanya sama, batch yang masuk lebih dulu didahulukan, lalu ID terkecil.
    private static final String URUTAN_FEFO =
            "tanggal_kedaluwarsa IS NULL, tanggal_kedaluwarsa, tanggal_masuk, id";

    // Satu koneksi yang dipakai semua method di class ini.
    private final Connection connection;

    /** @param connection koneksi MySQL yang sudah terbuka (tidak boleh null) */
    public MySQLBatchRepository(Connection connection) {
        // Gagal lebih awal dengan pesan jelas lebih baik daripada NullPointerException di tengah jalan.
        if (connection == null) {
            throw new IllegalArgumentException("Connection tidak boleh null.");
        }
        this.connection = connection;
    }

    @Override
    public void simpan(BatchProduk batch) throws SQLException {
        // Tanda tanya (?) adalah parameter; nilainya diisi lewat PreparedStatement agar aman dari SQL injection.
        String sql = "INSERT INTO batch_produk (produk_id, stok, tanggal_masuk, tanggal_kedaluwarsa) "
                + "VALUES (?, ?, ?, ?)";

        // RETURN_GENERATED_KEYS: minta database mengembalikan ID yang baru dibuat (AUTO_INCREMENT).
        // try-with-resources menutup statement otomatis, walaupun terjadi error.
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, batch);
            ps.executeUpdate();

            // Ambil ID yang dibuat database lalu simpan ke objek, supaya StokService bisa memakainya
            // (misalnya untuk mencatat TransaksiStok yang mengacu ke batch ini).
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    batch.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public List<BatchProduk> cariBatchPerProduk(int produkId) throws SQLException {
        String sql = "SELECT id, produk_id, stok, tanggal_masuk, tanggal_kedaluwarsa "
                + "FROM batch_produk WHERE produk_id = ? ORDER BY " + URUTAN_FEFO;

        List<BatchProduk> hasil = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, produkId); // mengisi tanda tanya pertama
            try (ResultSet rs = ps.executeQuery()) {
                // Setiap baris hasil query diubah menjadi satu objek BatchProduk.
                while (rs.next()) {
                    hasil.add(ubahBarisMenjadiObjek(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<BatchProduk> cariSemua() throws SQLException {
        // Dikelompokkan per produk dulu, baru urut FEFO di dalam tiap produk.
        String sql = "SELECT id, produk_id, stok, tanggal_masuk, tanggal_kedaluwarsa "
                + "FROM batch_produk ORDER BY produk_id, " + URUTAN_FEFO;

        List<BatchProduk> hasil = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(ubahBarisMenjadiObjek(rs));
            }
        }
        return hasil;
    }

    @Override
    public void ubah(BatchProduk batch) throws SQLException {
        String sql = "UPDATE batch_produk SET produk_id = ?, stok = ?, tanggal_masuk = ?, "
                + "tanggal_kedaluwarsa = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            isiParameter(ps, batch); // mengisi parameter 1 sampai 4
            ps.setInt(5, batch.getId()); // parameter 5 = batch mana yang diubah

            // executeUpdate mengembalikan jumlah baris yang terkena; 0 berarti ID batch tidak ada.
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Batch dengan ID " + batch.getId() + " tidak ditemukan.");
            }
        }
    }

    // ---------------------------------------------------------------------
    // Method bantu (private): dipakai bersama oleh method di atas.
    // ---------------------------------------------------------------------

    /** Mengisi parameter 1 sampai 4 (urutannya sama untuk INSERT dan UPDATE). */
    private void isiParameter(PreparedStatement ps, BatchProduk batch) throws SQLException {
        ps.setInt(1, batch.getProdukId());
        ps.setInt(2, batch.getStok());

        // LocalDate (Java) harus diubah menjadi java.sql.Date agar dimengerti JDBC.
        ps.setDate(3, Date.valueOf(batch.getTanggalMasuk()));

        // Tanggal kedaluwarsa boleh kosong: kirim NULL ke database, jangan memanggil Date.valueOf(null).
        if (batch.getTanggalKedaluwarsa() == null) {
            ps.setNull(4, Types.DATE);
        } else {
            ps.setDate(4, Date.valueOf(batch.getTanggalKedaluwarsa()));
        }
    }

    /** Mengubah satu baris hasil query menjadi objek BatchProduk. */
    private BatchProduk ubahBarisMenjadiObjek(ResultSet rs) throws SQLException {
        // Kolom tanggal_kedaluwarsa bisa NULL; getDate mengembalikan null untuk kasus itu.
        Date kedaluwarsa = rs.getDate("tanggal_kedaluwarsa");
        LocalDate tanggalKedaluwarsa = (kedaluwarsa == null) ? null : kedaluwarsa.toLocalDate();

        return new BatchProduk(
                rs.getInt("id"),
                rs.getInt("produk_id"),
                rs.getInt("stok"),
                rs.getDate("tanggal_masuk").toLocalDate(),
                tanggalKedaluwarsa);
    }
}
