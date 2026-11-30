package com.freshkeep.repository;

import com.freshkeep.model.*;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLProdukRepository implements ProdukRepository {

    private final DataSource dataSource;

    public MySQLProdukRepository(DataSource dataSource) {
        if (dataSource == null) {
            throw new IllegalArgumentException("DataSource tidak boleh null.");
        }
        this.dataSource = dataSource;
    }

    @Override
    public void simpan(Produk produk) throws SQLException {
        String sql = "INSERT INTO produk (nama, kategori, harga, satuan, stok_minimum) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            isiParameter(ps, produk);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        List<Produk> hasil = new ArrayList<>();

        String sql = "SELECT id, nama, kategori, harga, satuan, stok_minimum FROM produk ORDER BY nama";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String kategori = rs.getString("kategori");

                switch (kategori) {
                    case "MAKANAN" -> hasil.add(new ProdukMakanan(
                            rs.getInt("id"), rs.getString("nama"), kategori,
                            rs.getBigDecimal("harga"), rs.getString("satuan"),
                            rs.getInt("stok_minimum")));

                    case "MINUMAN" -> hasil.add(new ProdukMinuman(
                            rs.getInt("id"), rs.getString("nama"), kategori,
                            rs.getBigDecimal("harga"), rs.getString("satuan"),
                            rs.getInt("stok_minimum")));

                    case "NONMAKANAN" -> hasil.add(new ProdukNonMakanan(
                            rs.getInt("id"), rs.getString("nama"), kategori,
                            rs.getBigDecimal("harga"), rs.getString("satuan"),
                            rs.getInt("stok_minimum")));

                    default -> throw new SQLException(
                            "Kategori produk tidak dikenal: " + kategori);
                }
            }
        }

        return hasil;
    }

    @Override
    public void ubah(Produk produk) throws SQLException {
        String sql = "UPDATE produk SET nama=?, kategori=?, harga=?, satuan=?, stok_minimum=? WHERE id=?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            isiParameter(ps, produk);
            ps.setInt(6, produk.getId());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Produk tidak ditemukan.");
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id=?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Produk tidak ditemukan.");
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Produk produk)
            throws SQLException {

        ps.setString(1, produk.getNama());
        ps.setString(2, produk.getKategori());
        ps.setBigDecimal(3, produk.getHarga());
        ps.setString(4, produk.getSatuan());
        ps.setInt(5, produk.getStokMinimum());
    }
}
