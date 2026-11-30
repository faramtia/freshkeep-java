package com.freshkeep.controller;

import com.freshkeep.model.Produk;
import com.freshkeep.model.BatchProduk;
import com.freshkeep.model.TransaksiStok;
import com.freshkeep.model.JenisTransaksi;
import com.freshkeep.service.ProdukService;
import com.freshkeep.service.StokService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    private final ProdukService produkService;
    private final StokService stokService;

    public DashboardController(
            ProdukService produkService,
            StokService stokService) {
        this.produkService = produkService;
        this.stokService = stokService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {

        try {
            // Mengambil seluruh data dari database
            List<Produk> daftarProduk =
                    produkService.lihatSemuaProduk();

            List<TransaksiStok> daftarTransaksi =
                    stokService.lihatRiwayatTransaksi();

            List<BatchProduk> daftarBatch =
                    stokService.lihatSemuaBatch();

            // 1. Total produk
            int totalProduk = daftarProduk.size();

            // 2. Menghitung produk dengan stok menipis
            int stokMenipis = 0;

            for (Produk produk : daftarProduk) {
                int totalStok =
                        stokService.hitungTotalStok(produk.getId());

                if (totalStok <= produk.getStokMinimum()) {
                    stokMenipis++;
                }
            }

            // 3. Menghitung transaksi barang masuk
            long totalBarangMasuk = daftarTransaksi.stream()
                    .filter(t -> t.getJenis() == JenisTransaksi.MASUK)
                    .count();

            // 4. Menghitung batch mendekati kedaluwarsa
            LocalDate hariIni = LocalDate.now();
            LocalDate batasPeringatan = hariIni.plusDays(30);

            long mendekatiKedaluwarsa = daftarBatch.stream()
                    .filter(batch -> batch.getStok() > 0)
                    .filter(batch -> batch.getTanggalKedaluwarsa() != null)
                    .filter(batch ->
                            !batch.getTanggalKedaluwarsa().isBefore(hariIni)
                            && !batch.getTanggalKedaluwarsa()
                                    .isAfter(batasPeringatan))
                    .count();

            // 5. Menyiapkan nama produk untuk aktivitas terbaru
            Map<Integer, String> namaProdukMap =
                    daftarProduk.stream().collect(
                            Collectors.toMap(
                                    Produk::getId,
                                    Produk::getNama
                            )
                    );

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

            List<Map<String, Object>> aktivitasTerbaru =
                    new ArrayList<>();

            List<TransaksiStok> transaksiTerbaru =
                    daftarTransaksi.stream()
                            .sorted(Comparator.comparing(
                                    TransaksiStok::getTanggal
                            ).reversed())
                            .limit(5)
                            .collect(Collectors.toList());

            for (TransaksiStok transaksi : transaksiTerbaru) {

                Map<String, Object> aktivitas = new HashMap<>();

                aktivitas.put(
                        "namaProduk",
                        namaProdukMap.getOrDefault(
                                transaksi.getProdukId(),
                                "Produk tidak ditemukan"
                        )
                );

                aktivitas.put(
                        "jenisTransaksi",
                        transaksi.getJenis() == JenisTransaksi.MASUK
                                ? "Barang Masuk"
                                : "Barang Keluar"
                );

                aktivitas.put("jumlah", transaksi.getJumlah());

                aktivitas.put(
                        "tanggal",
                        transaksi.getTanggal().format(formatter)
                );

                aktivitas.put("status", "Berhasil");

                aktivitasTerbaru.add(aktivitas);
            }

            // Mengirim data ke halaman Dashboard
            model.addAttribute("totalProduk", totalProduk);
            model.addAttribute("stokMenipis", stokMenipis);
            model.addAttribute("totalBarangMasuk", totalBarangMasuk);
            model.addAttribute(
                    "mendekatiKedaluwarsa",
                    mendekatiKedaluwarsa
            );
            model.addAttribute("aktivitasTerbaru", aktivitasTerbaru);

        } catch (SQLException e) {
            model.addAttribute(
                    "errorDashboard",
                    "Gagal mengambil data Dashboard: " + e.getMessage()
            );

            model.addAttribute("totalProduk", 0);
            model.addAttribute("stokMenipis", 0);
            model.addAttribute("totalBarangMasuk", 0);
            model.addAttribute("mendekatiKedaluwarsa", 0);
            model.addAttribute(
                    "aktivitasTerbaru",
                    new ArrayList<>()
            );
        }

        return "index";
    }
}
