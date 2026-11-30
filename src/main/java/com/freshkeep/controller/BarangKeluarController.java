package com.freshkeep.controller;

import com.freshkeep.model.Produk;
import com.freshkeep.service.ProdukService;
import com.freshkeep.service.StokService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;
import java.util.List;

@Controller
@RequestMapping("/barang-keluar")
public class BarangKeluarController {

    // ID akun PEMILIK sementara.
    // Nanti diganti dengan ID pengguna yang sedang login.
    private static final int USER_ID = 1;

    private final ProdukService produkService;
    private final StokService stokService;

    public BarangKeluarController(
            ProdukService produkService,
            StokService stokService) {
        this.produkService = produkService;
        this.stokService = stokService;
    }

    // Menampilkan halaman barang keluar.
    @GetMapping
    public String tampilkanHalaman(Model model) {
        try {
            List<Produk> daftarProduk = produkService.lihatSemuaProduk();
            model.addAttribute("daftarProduk", daftarProduk);
        } catch (SQLException e) {
            model.addAttribute(
                "error",
                "Gagal mengambil data produk: " + e.getMessage()
            );
        }

        return "barang-keluar";
    }

    // Menyimpan pencatatan barang keluar.
    @PostMapping("/simpan")
    public String simpanBarangKeluar(
            @RequestParam int produkId,
            @RequestParam int jumlah,
            RedirectAttributes redirectAttributes) {

        try {
            stokService.catatBarangKeluar(
                produkId,
                jumlah,
                USER_ID
            );

            redirectAttributes.addFlashAttribute(
                "success",
                "Barang keluar berhasil dicatat."
            );

        } catch (SQLException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                "error",
                "Gagal mencatat barang keluar: " + e.getMessage()
            );
        }

        return "redirect:/barang-keluar";
    }
}
