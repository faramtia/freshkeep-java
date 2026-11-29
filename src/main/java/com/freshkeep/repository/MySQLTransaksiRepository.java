package com.freshkeep.repository;

import com.freshkeep.model.JenisTransaksi;
import com.freshkeep.model.TransaksiStok;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi TransaksiRepository memakai MySQL lewat JDBC.
 * Semua query SQL untuk tabel transaksi_stok ada di class ini saja.
 *
 * Catatan skema: kolom produk_id ada di tabel transaksi_stok pada file freshkeep_db.sql saat ini.
 * Jika kelompok nanti memakai skema yang menghapus kolom itu (produk diketahui lewat batch_id),
 * hapus produk_id dari INSERT, SELECT, dan method ubahBarisMenjadiObjek di bawah.
 */
public class MySQLTransaksiRepository implements TransaksiRepository {

    // Daftar kolom yang sama dipakai oleh dua query SELECT, jadi ditulis sekali di sini.
    private static final String KOLOM = "id, produk_id, batch_id, user_id, jenis, jumlah, tanggal";

    // Satu koneksi yang dipakai semua method di class ini.
    private final Connection connection;

    /** @param connection koneksi MySQL yang sudah terbuka (tidak boleh null) */
    public MySQLTransaksiRepository(Connection connection) {
        // Gagal lebih awal dengan pesan jelas lebih baik daripada NullPointerException di tengah jalan.
        if (connection == null) {
            throw new IllegalArgumentException("Connection tidak boleh null.");
        }
        this.connection = connection;
    }

    @Override
    public void simpan(TransaksiStok transaksi) throws SQLException {
        String sql = "INSERT INTO transaksi_stok (produk_id, batch_id, user_id, jenis, jumlah, tanggal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        // RETURN_GENERATED_KEYS: minta database mengembalikan ID yang baru dibuat (AUTO_INCREMENT).
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, transaksi.getProdukId());
            ps.setInt(2, transaksi.getBatchId());
            ps.setInt(3, transaksi.getUserId());

            // Enum disimpan sebagai teks "MASUK" atau "KELUAR" (name(), bukan getLabel()).
            ps.setString(4, transaksi.getJenis().name());
            ps.setInt(5, transaksi.getJumlah());

            // LocalDateTime (Java) diubah menjadi Timestamp agar dimengerti JDBC.
            ps.setTimestamp(6, Timestamp.valueOf(transaksi.getTanggal()));
            ps.executeUpdate();

            // Simpan ID dari database ke objek supaya pemanggil tahu nomor catatannya.
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    transaksi.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public List<TransaksiStok> cariSemua() throws SQLException {
        // Urut dari yang terbaru; id dipakai sebagai pembeda jika waktunya persis sama.
        String sql = "SELECT " + KOLOM + " FROM transaksi_stok ORDER BY tanggal DESC, id DESC";

        List<TransaksiStok> hasil = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(ubahBarisMenjadiObjek(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<TransaksiStok> cariBerdasarkanProduk(int produkId) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM transaksi_stok WHERE produk_id = ? "
                + "ORDER BY tanggal DESC, id DESC";

        List<TransaksiStok> hasil = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, produkId); // mengisi tanda tanya pertama
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(ubahBarisMenjadiObjek(rs));
                }
            }
        }
        return hasil;
    }

    /** Mengubah satu baris hasil query menjadi objek TransaksiStok. */
    private TransaksiStok ubahBarisMenjadiObjek(ResultSet rs) throws SQLException {
        // Pada skema lama kolom user_id boleh NULL; getInt mengembalikan 0 untuk NULL,
        // jadi wasNull() dipakai untuk memastikan data lama yang tidak lengkap terdeteksi.
        int userId = rs.getInt("user_id");
        if (rs.wasNull()) {
            throw new SQLException("Transaksi dengan ID " + rs.getInt("id") + " tidak punya user_id.");
        }

        return new TransaksiStok(
                rs.getInt("id"),
                rs.getInt("produk_id"),
                rs.getInt("batch_id"),
                userId,
                JenisTransaksi.valueOf(rs.getString("jenis")), // teks "MASUK"/"KELUAR" kembali menjadi enum
                rs.getInt("jumlah"),
                rs.getTimestamp("tanggal").toLocalDateTime());
    }
}
