package com.freshkeep;

import com.freshkeep.model.ProdukMakanan;
import com.freshkeep.model.ProdukMinuman;
import com.freshkeep.model.ProdukNonMakanan;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class ProdukTest {
    @Test void produkMakananMenyimpanDataDenganBenar() {
        var produk = new ProdukMakanan(1, "Mi Instan", "MAKANAN", new BigDecimal("3500.00"), "bungkus", 10);
        assertEquals("Mi Instan", produk.getNama());
        assertEquals("MAKANAN", produk.getKategori());
        assertEquals(new BigDecimal("3500.00"), produk.getHarga());
        assertEquals("Produk makanan", produk.getInfoKhusus());
    }

    @Test void produkMinumanMemilikiInfoKhusus() {
        var produk = new ProdukMinuman(2, "Air Mineral", "MINUMAN", 3000, "botol", 5);
        assertEquals("Produk minuman", produk.getInfoKhusus());
    }

    @Test void produkNonMakananMemilikiInfoKhusus() {
        var produk = new ProdukNonMakanan(3, "Sabun", "NONMAKANAN", 5000, "pcs", 3);
        assertEquals("Produk nonmakanan", produk.getInfoKhusus());
    }

    @Test void hargaTidakBolehNegatif() {
        assertThrows(IllegalArgumentException.class,
            () -> new ProdukMakanan(1, "Mi", "MAKANAN", -100, "bungkus", 0));
    }

    @Test void stokMinimumTidakBolehNegatif() {
        assertThrows(IllegalArgumentException.class,
            () -> new ProdukMinuman(1, "Air", "MINUMAN", 3000, "botol", -1));
    }

    @Test void kategoriSubclassHarusSesuai() {
        assertThrows(IllegalArgumentException.class,
            () -> new ProdukMakanan(1, "Air", "MINUMAN", 3000, "botol", 0));
    }
}
