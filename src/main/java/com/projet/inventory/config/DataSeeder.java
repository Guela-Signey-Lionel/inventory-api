package com.projet.inventory.config;

import com.projet.inventory.entity.Product;
import com.projet.inventory.enums.Category;
import com.projet.inventory.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Insère des produits de démonstration uniquement si la table est vide.
 * Inclut des produits en stock normal, stock bas et rupture de stock
 * pour illustrer le système d'alertes.
 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {

                // ---- Stock normal ----
                save(productRepository, "Laptop Dell XPS 15",
                        "Ordinateur portable 15 pouces, Intel Core i7, 16 Go RAM",
                        new BigDecimal("850000.00"), 25, Category.INFORMATIQUE, "DELL-XPS15-001");

                save(productRepository, "Smartphone Samsung Galaxy S24",
                        "Téléphone 256 Go, écran AMOLED 6.2 pouces",
                        new BigDecimal("450000.00"), 40, Category.ELECTRONIQUE, "SAMS-S24-001");

                save(productRepository, "Chaise de bureau ergonomique",
                        "Chaise réglable avec support lombaire",
                        new BigDecimal("75000.00"), 15, Category.MOBILIER, "CHAISE-ERGO-001");

                save(productRepository, "Casque Bluetooth Sony WH-1000XM5",
                        "Casque à réduction de bruit active",
                        new BigDecimal("120000.00"), 20, Category.ELECTRONIQUE, "SONY-WH1000-001");

                save(productRepository, "Clavier mécanique Keychron K2",
                        "Clavier sans fil, switch Blue",
                        new BigDecimal("55000.00"), 12, Category.INFORMATIQUE, "KEYCHRON-K2-001");

                // ---- Stock bas (≤ 5 unités — déclenche les alertes) ----
                save(productRepository, "Souris sans fil Logitech MX Master 3",
                        "Souris ergonomique haute précision",
                        new BigDecimal("38000.00"), 4, Category.INFORMATIQUE, "LOGI-MXM3-001");

                save(productRepository, "Webcam HD Logitech C920",
                        "Caméra 1080p pour visioconférence",
                        new BigDecimal("28000.00"), 3, Category.INFORMATIQUE, "LOGI-C920-001");

                save(productRepository, "Disque SSD Samsung 1 To",
                        "SSD NVMe M.2 PCIe 4.0",
                        new BigDecimal("42000.00"), 5, Category.INFORMATIQUE, "SAMS-SSD1T-001");

                // ---- Rupture de stock (quantité = 0) ----
                save(productRepository, "Écran LG UltraWide 34 pouces",
                        "Moniteur 3440x1440, 144Hz, IPS",
                        new BigDecimal("320000.00"), 0, Category.ELECTRONIQUE, "LG-UW34-001");

                save(productRepository, "Hub USB-C 7 en 1",
                        "Hub avec HDMI 4K, USB 3.0, lecteur de cartes",
                        new BigDecimal("18000.00"), 0, Category.INFORMATIQUE, "HUB-USBC-001");

                System.out.println("✅ Inventaire de démonstration initialisé :");
                System.out.println("   → 5 produits en stock normal");
                System.out.println("   → 3 produits en stock bas (≤ 5 unités) ⚠️");
                System.out.println("   → 2 produits en rupture de stock ❌");
            } else {
                System.out.println("ℹ️  Base de données déjà peuplée, seed ignoré.");
            }
        };
    }

    private void save(ProductRepository repo, String name, String description,
                      BigDecimal price, int quantity, Category category, String sku) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantityInStock(quantity);
        product.setCategory(category);
        product.setSku(sku);
        repo.save(product);
    }
}
