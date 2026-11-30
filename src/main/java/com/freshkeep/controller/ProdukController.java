
package com.freshkeep.controller;

import com.freshkeep.model.Produk;
import com.freshkeep.model.ProdukMakanan;
import com.freshkeep.model.ProdukMinuman;
import com.freshkeep.model.ProdukNonMakanan;
import com.freshkeep.service.ProdukService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@Controller
@RequestMapping("/produk")
public class ProdukController {

    private final ProdukService produkService;

    public ProdukController(ProdukService produkService) {
        this.produkService = produkService;
    }

    // MENAMPILKAN DAFTAR PRODUK
    @GetMapping
    public String tampilkanProduk(Model model) {
        try {
            List<Produk> daftarProduk =
                    produkService.lihatSemuaProduk();

            model.addAttribute("daftarProduk", daftarProduk);

        } catch (SQLException e) {
            model.addAttribute("error",
                    "Gagal mengambil data produk: " + e.getMessage());
        }

        return "produk";
    }

    // MENAMPILKAN FORM TAMBAH PRODUK
    @GetMapping("/tambah")
    public String tampilkanFormTambah() {
        return "tambah-produk";
    }

    // MENYIMPAN PRODUK BARU
    @PostMapping("/simpan")
    public String simpanProduk(
            @RequestParam String nama,
            @RequestParam String kategori,
            @RequestParam BigDecimal harga,
            @RequestParam String satuan,
            @RequestParam int stokMinimum,
            Model model) {

        try {
            Produk produk = buatProduk(
                    0, nama, kategori, harga, satuan, stokMinimum);

            produkService.tambahProduk(produk);

            return "redirect:/produk";

        } catch (SQLException | IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "tambah-produk";
        }
    }

    // MENAMPILKAN FORM EDIT PRODUK
    @GetMapping("/edit/{id}")
    public String tampilkanFormEdit(
            @PathVariable int id,
            Model model) {

        try {
            Produk produk = produkService.lihatSemuaProduk()
                    .stream()
                    .filter(p -> p.getId() == id)
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Produk tidak ditemukan."));

            model.addAttribute("produk", produk);

            return "edit-produk";

        } catch (SQLException | IllegalArgumentException e) {
            return "redirect:/produk";
        }
    }

    // MEMPERBARUI DATA PRODUK
    @PostMapping("/edit/{id}")
    public String ubahProduk(
            @PathVariable int id,
            @RequestParam String nama,
            @RequestParam String kategori,
            @RequestParam BigDecimal harga,
            @RequestParam String satuan,
            @RequestParam int stokMinimum,
            Model model) {

        try {
            Produk produk = buatProduk(
                    id, nama, kategori, harga, satuan, stokMinimum);

            produkService.ubahProduk(produk);

            return "redirect:/produk";

        } catch (SQLException | IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/produk/edit/" + id;
        }
    }

    // MENGHAPUS PRODUK
    @PostMapping("/hapus/{id}")
    public String hapusProduk(@PathVariable int id) {

        try {
            produkService.hapusProduk(id);

        } catch (SQLException | IllegalArgumentException e) {
            System.err.println(
                    "Gagal menghapus produk: " + e.getMessage());
        }

        return "redirect:/produk";
    }

    // MEMBUAT OBJEK PRODUK SESUAI KATEGORI
    private Produk buatProduk(
            int id,
            String nama,
            String kategori,
            BigDecimal harga,
            String satuan,
            int stokMinimum) {

        return switch (kategori) {
            case "MAKANAN" ->
                    new ProdukMakanan(
                            id, nama, kategori, harga, satuan, stokMinimum);

            case "MINUMAN" ->
                    new ProdukMinuman(
                            id, nama, kategori, harga, satuan, stokMinimum);

            case "NONMAKANAN" ->
                    new ProdukNonMakanan(
                            id, nama, kategori, harga, satuan, stokMinimum);

            default ->
                    throw new IllegalArgumentException(
                            "Kategori produk tidak valid.");
        };
    }
}
