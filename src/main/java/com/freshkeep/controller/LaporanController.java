package com.freshkeep.controller;

import com.freshkeep.model.Produk;
import com.freshkeep.model.TransaksiStok;
import com.freshkeep.service.ProdukService;
import com.freshkeep.service.StokService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/laporan")
public class LaporanController {

    private final ProdukService produkService;
    private final StokService stokService;

    public LaporanController(
            ProdukService produkService,
            StokService stokService) {
        this.produkService = produkService;
        this.stokService = stokService;
    }

    @GetMapping
    public String tampilkanLaporan(Model model) {
        try {
            List<Produk> daftarProduk =
                produkService.lihatSemuaProduk();

            List<TransaksiStok> daftarTransaksi =
                stokService.lihatRiwayatTransaksi();

            // Menghitung stok setiap produk.
            Map<Integer, Integer> stokProduk = new HashMap<>();

            for (Produk produk : daftarProduk) {
                int totalStok =
                    stokService.hitungTotalStok(produk.getId());

                stokProduk.put(produk.getId(), totalStok);
            }

            // Menghitung jumlah transaksi masuk dan keluar.
            long totalTransaksiMasuk = daftarTransaksi.stream()
                .filter(t -> t.getJenis().name().equals("MASUK"))
                .count();

            long totalTransaksiKeluar = daftarTransaksi.stream()
                .filter(t -> t.getJenis().name().equals("KELUAR"))
                .count();

            // Menghitung total kuantitas barang masuk dan keluar.
            int totalBarangMasuk = daftarTransaksi.stream()
                .filter(t -> t.getJenis().name().equals("MASUK"))
                .mapToInt(TransaksiStok::getJumlah)
                .sum();

            int totalBarangKeluar = daftarTransaksi.stream()
                .filter(t -> t.getJenis().name().equals("KELUAR"))
                .mapToInt(TransaksiStok::getJumlah)
                .sum();

            model.addAttribute("daftarProduk", daftarProduk);
            model.addAttribute("daftarTransaksi", daftarTransaksi);
            model.addAttribute("stokProduk", stokProduk);

            model.addAttribute("totalProduk", daftarProduk.size());
            model.addAttribute("totalTransaksiMasuk", totalTransaksiMasuk);
            model.addAttribute("totalTransaksiKeluar", totalTransaksiKeluar);
            model.addAttribute("totalBarangMasuk", totalBarangMasuk);
            model.addAttribute("totalBarangKeluar", totalBarangKeluar);

        } catch (SQLException e) {
            model.addAttribute(
                "error",
                "Gagal mengambil data laporan: " + e.getMessage()
            );
        }

        return "laporan";
    }
}
