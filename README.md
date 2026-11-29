# FreshKeep – Inventaris Toko Kelontong (kerangka project)

Kerangka folder untuk project OOP kelompok (3 anggota). Semua file Java masih kosong (stub) dan berisi komentar `TODO` tentang tugasnya.
Asumsi teknologi: Java 17, Java Swing, MySQL (JDBC), Maven. Sesuaikan jika dosen menentukan lain.

## Struktur

```
FreshKeep/
├── pom.xml
├── database/freshkeep_db.sql
└── src/
    ├── main/java/com/freshkeep/
    │   ├── Main.java
    │   ├── model/         Produk (abstract), ProdukMakanan, ProdukMinuman, ProdukNonMakanan,
    │   │                  BatchProduk, TransaksiStok, User, JenisTransaksi, StatusKedaluwarsa
    │   ├── repository/    ProdukRepository, BatchRepository, TransaksiRepository, UserRepository
    │   │                  + implementasi MySQL masing-masing
    │   ├── database/      DatabaseConnection
    │   ├── service/       ProdukService, StokService, KedaluwarsaService, LaporanStok
    │   └── view/          MainFrame, DashboardPanel, ProdukPanel, TransaksiPanel, LaporanPanel, Theme
    └── test/java/com/freshkeep/   ProdukTest, BatchProdukTest, StokServiceTest
```

## Pembagian modul (sesuai resume)

| Anggota | Modul | File |
|---|---|---|
| 1 | Produk dan pengguna | `Produk`, `ProdukMakanan`, `ProdukMinuman`, `ProdukNonMakanan`, `User`, `ProdukRepository`, `UserRepository` (+ MySQL), `ProdukService`, `ProdukTest` |
| 2 | Stok dan batch | `BatchProduk`, `TransaksiStok`, `BatchRepository`, `TransaksiRepository` (+ MySQL), `StokService` (FEFO), `BatchProdukTest`, `StokServiceTest` |
| 3 | Antarmuka, laporan, integrasi | semua file di `view/`, `Main`, `KedaluwarsaService`, `LaporanStok` |

## Penerapan 4 pilar OOP

| Pilar | Di mana |
|---|---|
| Encapsulation | Atribut `stok` pada `BatchProduk` private; berubah lewat `tambahStok()` dan `kurangiStok()` yang menolak stok negatif |
| Inheritance | `ProdukMakanan`, `ProdukMinuman`, `ProdukNonMakanan` mewarisi `Produk` |
| Polymorphism | `getInfoKhusus()` di-override di setiap subclass produk |
| Abstraction | `Produk` abstract (tidak bisa dibuat langsung); repository berupa interface |

## Hal yang perlu disepakati sebelum coding

1. Atribut dan nama method (`tambahStok()`, `kurangiStok()`, `hitungTotalStok()`, `getInfoKhusus()`) agar modul bisa digabung tanpa konflik.
2. Hubungan antarclass: satu `Produk` punya banyak `BatchProduk`; `TransaksiStok` mengacu ke produk dan batch.
3. Teknologi antarmuka (Swing atau web) dan apakah database wajib, sesuai ketentuan dosen.
4. Tambahan dari kami yang tidak ada di resume dan boleh diubah: `stokMinimum` pada `Produk` (untuk notifikasi stok menipis), enum `JenisTransaksi` dan `StatusKedaluwarsa`, serta `tanggal_kedaluwarsa` yang boleh kosong untuk produk tanpa masa berlaku.
