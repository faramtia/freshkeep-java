package com.freshkeep.config;

import com.freshkeep.repository.MySQLProdukRepository;
import com.freshkeep.repository.ProdukRepository;
import com.freshkeep.repository.BatchRepository;
import com.freshkeep.repository.MySQLBatchRepository;
import com.freshkeep.repository.TransaksiRepository;
import com.freshkeep.repository.MySQLTransaksiRepository;

import com.freshkeep.service.ProdukService;
import com.freshkeep.service.StokService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Configuration
public class AppConfig {

    // Koneksi database bersama untuk proses stok.
    @Bean(destroyMethod = "close")
    public Connection databaseConnection(DataSource dataSource)
            throws SQLException {
        return dataSource.getConnection();
    }

    // Repository produk.
    @Bean
    public ProdukRepository produkRepository(DataSource dataSource) {
        return new MySQLProdukRepository(dataSource);
    }

    // Service produk.
    @Bean
    public ProdukService produkService(ProdukRepository repository) {
        return new ProdukService(repository);
    }

    // Repository batch produk.
    @Bean
    public BatchRepository batchRepository(Connection connection) {
        return new MySQLBatchRepository(connection);
    }

    // Repository transaksi stok.
    @Bean
    public TransaksiRepository transaksiRepository(Connection connection) {
        return new MySQLTransaksiRepository(connection);
    }

    // Service untuk mengelola stok masuk dan keluar.
    @Bean
    public StokService stokService(
            BatchRepository batchRepository,
            TransaksiRepository transaksiRepository,
            Connection connection) {

        return new StokService(
                batchRepository,
                transaksiRepository,
                connection
        );
    }
}
