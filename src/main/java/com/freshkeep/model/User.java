package com.freshkeep.model;

import java.util.Locale;

/** Pengguna aplikasi FreshKeep: pemilik toko atau pegawai. */
public class User {
    private int id;
    private String username;
    private String password; // Simpan hash password, bukan password teks biasa.
    private String nama;
    private String peran;

    public User(int id, String username, String password, String nama, String peran) {
        setId(id);
        setUsername(username);
        setPassword(password);
        setNama(nama);
        setPeran(peran);
    }
    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID pengguna tidak boleh negatif.");
        this.id = id;
    }
    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username wajib diisi.");
        this.username = username.trim();
    }
    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password/hash password wajib diisi.");
        this.password = password;
    }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        this.nama = nama.trim();
    }
    public String getPeran() { return peran; }
    public void setPeran(String peran) {
        if (peran == null) throw new IllegalArgumentException("Peran wajib diisi.");
        String value = peran.trim().toUpperCase(Locale.ROOT);
        if (!value.equals("PEMILIK") && !value.equals("PEGAWAI")) {
            throw new IllegalArgumentException("Peran harus PEMILIK atau PEGAWAI.");
        }
        this.peran = value;
    }
}
