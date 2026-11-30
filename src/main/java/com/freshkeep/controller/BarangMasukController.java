package com.freshkeep.controller;

import com.freshkeep.model.Produk;
import com.freshkeep.service.ProdukService;
import com.freshkeep.service.StokService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/barang-masuk")
public class BarangMasukController {

    // ID akun PEMILIK sementara.
    // Nanti diganti dengan ID pengguna yang sedang login.
    private static final int USER_ID = 1;

    private final ProdukService produkService;
    private final StokService stokService;

    public BarangMasukController(
            ProdukService produkService,
            StokService stokService) {
        this.produkService = produkService;
        this.stokService = stokService;
    }

    // Menampilkan halaman barang masuk.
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

        return "barang-masuk";
    }

    // Menyimpan pencatatan barang masuk.
    @PostMapping("/simpan")
    public String simpanBarangMasuk(
            @RequestParam int produkId,
            @RequestParam int jumlah,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tanggalMasuk,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tanggalKedaluwarsa,
            RedirectAttributes redirectAttributes) {

        try {
            stokService.catatBarangMasuk(
                produkId,
                jumlah,
                tanggalMasuk,
                tanggalKedaluwarsa,
                USER_ID
            );

            redirectAttributes.addFlashAttribute(
                "success",
                "Barang masuk berhasil dicatat."
            );

        } catch (SQLException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                "error",
                "Gagal mencatat barang masuk: " + e.getMessage()
            );
        }

        return "redirect:/barang-masuk";
    }
}
