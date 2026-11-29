package com.freshkeep.repository;

import com.freshkeep.model.Produk;
import java.sql.SQLException;
import java.util.List;

/** Kontrak akses data produk. */
public interface ProdukRepository {
    void simpan(Produk produk) throws SQLException;
    List<Produk> cariSemua() throws SQLException;
    void ubah(Produk produk) throws SQLException;
    void hapus(int id) throws SQLException;
}
