package com.projet.inventory.repository;

import com.projet.inventory.entity.Product;
import com.projet.inventory.enums.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Tous les produits triés par nom
    @Query("SELECT p FROM Product p ORDER BY p.name ASC")
    List<Product> findAllOrderByName();

    // Produits en stock bas (quantité <= seuil)
    @Query("SELECT p FROM Product p WHERE p.quantityInStock <= :threshold ORDER BY p.quantityInStock ASC")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    // Produits en rupture de stock
    @Query("SELECT p FROM Product p WHERE p.quantityInStock = 0 ORDER BY p.name ASC")
    List<Product> findOutOfStockProducts();

    // Recherche par nom (insensible à la casse)
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY p.name ASC")
    List<Product> findByNameContainingIgnoreCase(@Param("name") String name);

    // Filtrer par catégorie
    @Query("SELECT p FROM Product p WHERE p.category = :category ORDER BY p.name ASC")
    List<Product> findByCategory(@Param("category") Category category);

    // Vérifier l'unicité du SKU (hors produit en cours de modification)
    @Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.sku = :sku AND p.id != :excludeId")
    boolean existsBySkuAndIdNot(@Param("sku") String sku, @Param("excludeId") Long excludeId);

    // Vérifier l'unicité du SKU (pour création)
    @Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.sku = :sku")
    boolean existsBySku(@Param("sku") String sku);

    // Valeur totale de l'inventaire
    @Query("SELECT COALESCE(SUM(p.price * p.quantityInStock), 0) FROM Product p")
    BigDecimal calculateTotalInventoryValue();

    // Nombre de produits en stock bas
    @Query("SELECT COUNT(p) FROM Product p WHERE p.quantityInStock <= :threshold")
    long countLowStockProducts(@Param("threshold") int threshold);

    // Nombre de produits en rupture
    @Query("SELECT COUNT(p) FROM Product p WHERE p.quantityInStock = 0")
    long countOutOfStockProducts();

    // Recherche par SKU
    @Query("SELECT p FROM Product p WHERE p.sku = :sku")
    Optional<Product> findBySku(@Param("sku") String sku);
}
