package com.freshkeep.controller;

import com.freshkeep.model.Produk;
import com.freshkeep.service.ProdukService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/kategori")
public class KategoriController {

    private final ProdukService produkService;

    public KategoriController(ProdukService produkService) {
        this.produkService = produkService;
    }

    @GetMapping
    public String tampilkanKategori(Model model) {

        // Siapkan semua kategori dengan list kosong.
        Map<String, List<Produk>> produkPerKategori = new HashMap<>();

        produkPerKategori.put("MAKANAN", new ArrayList<>());
        produkPerKategori.put("MINUMAN", new ArrayList<>());
        produkPerKategori.put("NONMAKANAN", new ArrayList<>());

        int totalProduk = 0;

        try {
            List<Produk> daftarProduk =
                produkService.lihatSemuaProduk();

            // Kelompokkan produk berdasarkan kategori.
            Map<String, List<Produk>> hasilPengelompokan =
                daftarProduk.stream()
                    .collect(Collectors.groupingBy(Produk::getKategori));

            // Masukkan hasil ke kategori yang sudah disiapkan.
            produkPerKategori.putAll(hasilPengelompokan);

            totalProduk = daftarProduk.size();

        } catch (SQLException e) {
            model.addAttribute(
                "error",
                "Gagal mengambil data kategori: " + e.getMessage()
            );
        }

        model.addAttribute("produkPerKategori", produkPerKategori);
        model.addAttribute("totalProduk", totalProduk);

        return "kategori";
    }
}
