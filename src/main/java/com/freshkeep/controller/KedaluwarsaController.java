package com.freshkeep.controller;

import com.freshkeep.model.BatchProduk;
import com.freshkeep.model.Produk;
import com.freshkeep.service.ProdukService;
import com.freshkeep.service.StokService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/kedaluwarsa")
public class KedaluwarsaController {

    private final ProdukService produkService;
    private final StokService stokService;

    public KedaluwarsaController(
            ProdukService produkService,
            StokService stokService) {
        this.produkService = produkService;
        this.stokService = stokService;
    }

    @GetMapping
    public String tampilkanKedaluwarsa(Model model) {
        try {
            List<BatchProduk> daftarBatch = stokService.lihatSemuaBatch();
            List<Produk> daftarProduk = produkService.lihatSemuaProduk();

            // Mengurutkan batch berdasarkan tanggal kedaluwarsa.
            daftarBatch.sort(
                Comparator.comparing(
                    BatchProduk::getTanggalKedaluwarsa,
                    Comparator.nullsLast(Comparator.naturalOrder())
                )
            );

            // Menghubungkan ID produk dengan nama produk.
            Map<Integer, String> namaProduk = daftarProduk.stream()
                .collect(Collectors.toMap(
                    Produk::getId,
                    Produk::getNama,
                    (namaLama, namaBaru) -> namaLama
                ));

            LocalDate hariIni = LocalDate.now();
            LocalDate batasPeringatan = hariIni.plusDays(30);

            model.addAttribute("daftarBatch", daftarBatch);
            model.addAttribute("namaProduk", namaProduk);
            model.addAttribute("hariIni", hariIni);
            model.addAttribute("batasPeringatan", batasPeringatan);

        } catch (SQLException e) {
            model.addAttribute(
                "error",
                "Gagal mengambil data kedaluwarsa: " + e.getMessage()
            );
        }

        return "kedaluwarsa";
    }
}
