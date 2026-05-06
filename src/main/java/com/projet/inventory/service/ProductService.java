package com.projet.inventory.service;

import com.projet.inventory.dto.InventoryDto;
import com.projet.inventory.entity.Product;
import com.projet.inventory.enums.Category;
import com.projet.inventory.exception.InsufficientStockException;
import com.projet.inventory.exception.ProductNotFoundException;
import com.projet.inventory.exception.SkuAlreadyExistsException;
import com.projet.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    @Value("${app.inventory.low-stock-threshold}")
    private int lowStockThreshold;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ---- CRUD ----

    public InventoryDto.ProductResponse createProduct(InventoryDto.CreateProductRequest request) {
        // Vérification unicité du SKU
        if (request.sku() != null && !request.sku().isBlank()) {
            if (productRepository.existsBySku(request.sku())) {
                throw new SkuAlreadyExistsException(request.sku());
            }
        }

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantityInStock(request.quantityInStock());
        product.setCategory(request.category() != null ? request.category() : Category.AUTRE);
        product.setSku(request.sku());

        Product saved = productRepository.save(product);

        // Log d'alerte si le produit est créé avec un stock bas
        if (saved.getQuantityInStock() <= lowStockThreshold) {
            System.out.printf("⚠️  ALERTE STOCK BAS — Produit '%s' créé avec seulement %d unité(s) en stock.%n",
                    saved.getName(), saved.getQuantityInStock());
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InventoryDto.ProductResponse> getAllProducts(String name, Category category) {
        List<Product> products;

        if (name != null && !name.isBlank()) {
            products = productRepository.findByNameContainingIgnoreCase(name);
        } else if (category != null) {
            products = productRepository.findByCategory(category);
        } else {
            products = productRepository.findAllOrderByName();
        }

        return products.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InventoryDto.ProductResponse getProductById(Long id) {
        return toResponse(findById(id));
    }

    public InventoryDto.ProductResponse updateProduct(Long id, InventoryDto.UpdateProductRequest request) {
        Product product = findById(id);

        // Vérification unicité SKU (en excluant le produit courant)
        if (request.sku() != null && !request.sku().isBlank()) {
            if (productRepository.existsBySkuAndIdNot(request.sku(), id)) {
                throw new SkuAlreadyExistsException(request.sku());
            }
        }

        if (request.name() != null && !request.name().isBlank()) {
            product.setName(request.name());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
        }
        if (request.price() != null) {
            product.setPrice(request.price());
        }
        if (request.quantityInStock() != null) {
            product.setQuantityInStock(request.quantityInStock());
        }
        if (request.category() != null) {
            product.setCategory(request.category());
        }
        if (request.sku() != null) {
            product.setSku(request.sku());
        }

        Product updated = productRepository.save(product);

        // Log d'alerte si le stock passe en dessous du seuil après mise à jour
        if (updated.getQuantityInStock() <= lowStockThreshold) {
            System.out.printf("⚠️  ALERTE STOCK BAS — Produit '%s' : %d unité(s) restante(s) (seuil : %d).%n",
                    updated.getName(), updated.getQuantityInStock(), lowStockThreshold);
        }

        return toResponse(updated);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    // ---- Gestion du stock ----

    public InventoryDto.ProductResponse adjustStock(Long id, InventoryDto.AdjustStockRequest request) {
        Product product = findById(id);

        int newQuantity = product.getQuantityInStock() + request.quantity();

        // Empêcher un stock négatif
        if (newQuantity < 0) {
            throw new InsufficientStockException(
                    product.getName(),
                    Math.abs(request.quantity()),
                    product.getQuantityInStock()
            );
        }

        product.setQuantityInStock(newQuantity);
        Product updated = productRepository.save(product);

        // Log d'alerte si le nouveau stock est bas
        if (updated.getQuantityInStock() <= lowStockThreshold) {
            System.out.printf("⚠️  ALERTE STOCK BAS — Produit '%s' : %d unité(s) restante(s) après ajustement (%s).%n",
                    updated.getName(), updated.getQuantityInStock(),
                    request.reason() != null ? request.reason() : "aucun motif");
        }

        return toResponse(updated);
    }

    // ---- Alertes ----

    @Transactional(readOnly = true)
    public InventoryDto.LowStockAlertResponse getLowStockAlerts() {
        List<Product> lowStockProducts = productRepository.findLowStockProducts(lowStockThreshold);
        List<InventoryDto.ProductResponse> responses = lowStockProducts.stream()
                .map(this::toResponse)
                .toList();
        return new InventoryDto.LowStockAlertResponse(lowStockThreshold, responses.size(), responses);
    }

    @Transactional(readOnly = true)
    public List<InventoryDto.ProductResponse> getOutOfStockProducts() {
        return productRepository.findOutOfStockProducts().stream()
                .map(this::toResponse)
                .toList();
    }

    // ---- Statistiques ----

    @Transactional(readOnly = true)
    public InventoryDto.InventoryStatsResponse getStats() {
        return new InventoryDto.InventoryStatsResponse(
                productRepository.count(),
                productRepository.calculateTotalInventoryValue(),
                productRepository.countLowStockProducts(lowStockThreshold),
                productRepository.countOutOfStockProducts(),
                lowStockThreshold
        );
    }

    // ---- Helpers ----

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private InventoryDto.ProductResponse toResponse(Product product) {
        return new InventoryDto.ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantityInStock(),
                product.getCategory(),
                product.getSku(),
                product.getQuantityInStock() <= lowStockThreshold,
                product.getCreatedAt() != null ? product.getCreatedAt().toString() : null,
                product.getUpdatedAt() != null ? product.getUpdatedAt().toString() : null
        );
    }
}
