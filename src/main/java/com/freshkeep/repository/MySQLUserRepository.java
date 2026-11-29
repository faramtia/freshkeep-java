package com.freshkeep.repository;

import com.freshkeep.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Implementasi UserRepository menggunakan MySQL JDBC. Connection diinjeksi dari luar. */
public class MySQLUserRepository implements UserRepository {
    private final Connection connection;
    public MySQLUserRepository(Connection connection) {
        if (connection == null) throw new IllegalArgumentException("Connection tidak boleh null.");
        this.connection = connection;
    }

    @Override public void simpan(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, nama, peran) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            isiParameter(ps, user); ps.executeUpdate();
        }
    }

    @Override public List<User> cariSemua() throws SQLException {
        List<User> hasil = new ArrayList<>();
        String sql = "SELECT id, username, password, nama, peran FROM users ORDER BY nama";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(dariResultSet(rs));
        }
        return hasil;
    }

    @Override public User cariBerdasarkanUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, nama, peran FROM users WHERE username=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? dariResultSet(rs) : null; }
        }
    }

    @Override public void ubah(User user) throws SQLException {
        String sql = "UPDATE users SET username=?, password=?, nama=?, peran=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            isiParameter(ps, user); ps.setInt(5, user.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("Pengguna dengan ID " + user.getId() + " tidak ditemukan.");
        }
    }

    @Override public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Pengguna dengan ID " + id + " tidak ditemukan.");
        }
    }

    private void isiParameter(PreparedStatement ps, User user) throws SQLException {
        ps.setString(1, user.getUsername()); ps.setString(2, user.getPassword());
        ps.setString(3, user.getNama()); ps.setString(4, user.getPeran());
    }
    private User dariResultSet(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("nama"), rs.getString("peran"));
    }
}
