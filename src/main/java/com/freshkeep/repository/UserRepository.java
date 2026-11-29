package com.freshkeep.repository;

import com.freshkeep.model.User;
import java.sql.SQLException;
import java.util.List;

/** Kontrak akses data pengguna. */
public interface UserRepository {
    void simpan(User user) throws SQLException;
    List<User> cariSemua() throws SQLException;
    User cariBerdasarkanUsername(String username) throws SQLException;
    void ubah(User user) throws SQLException;
    void hapus(int id) throws SQLException;
}
