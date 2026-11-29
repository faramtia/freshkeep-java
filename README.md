# FreshKeep – Inventaris Toko Kelontong (kerangka project)

Kerangka folder untuk project OOP kelompok (3 anggota).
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
