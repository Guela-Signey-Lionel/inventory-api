package com.projet.inventory.dto;

import com.projet.inventory.enums.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public class InventoryDto {

    // ==================== PRODUIT ====================

    public record CreateProductRequest(
            @NotBlank(message = "Le nom du produit est obligatoire")
            @Schema(description = "Nom du produit", example = "Laptop Dell XPS 15")
            String name,

            @Schema(description = "Description détaillée", example = "Ordinateur portable haute performance")
            String description,

            @NotNull(message = "Le prix est obligatoire")
            @DecimalMin(value = "0.01", message = "Le prix doit être supérieur à 0")
            @Schema(description = "Prix unitaire en FCFA", example = "850000.00")
            BigDecimal price,

            @NotNull(message = "La quantité en stock est obligatoire")
            @Min(value = 0, message = "La quantité ne peut pas être négative")
            @Schema(description = "Quantité disponible en stock", example = "10")
            Integer quantityInStock,

            @Schema(description = "Catégorie du produit", example = "INFORMATIQUE")
            Category category,

            @Schema(description = "Référence unique du produit (SKU)", example = "DELL-XPS15-2025")
            String sku
    ) {}

    public record UpdateProductRequest(
            @Schema(description = "Nouveau nom du produit")
            String name,

            @Schema(description = "Nouvelle description")
            String description,

            @DecimalMin(value = "0.01", message = "Le prix doit être supérieur à 0")
            @Schema(description = "Nouveau prix")
            BigDecimal price,

            @Min(value = 0, message = "La quantité ne peut pas être négative")
            @Schema(description = "Nouvelle quantité en stock")
            Integer quantityInStock,

            @Schema(description = "Nouvelle catégorie")
            Category category,

            @Schema(description = "Nouvelle référence SKU")
            String sku
    ) {}

    public record AdjustStockRequest(
            @NotNull(message = "La quantité est obligatoire")
            @Schema(description = "Quantité à ajouter (positif) ou retirer (négatif)", example = "-3")
            Integer quantity,

            @Schema(description = "Motif de l'ajustement", example = "Vente en magasin")
            String reason
    ) {}

    public record ProductResponse(
            @Schema(description = "Identifiant du produit")
            Long id,

            @Schema(description = "Nom du produit")
            String name,

            @Schema(description = "Description du produit")
            String description,

            @Schema(description = "Prix unitaire")
            BigDecimal price,

            @Schema(description = "Quantité en stock")
            Integer quantityInStock,

            @Schema(description = "Catégorie")
            Category category,

            @Schema(description = "Référence SKU")
            String sku,

            @Schema(description = "Indique si le stock est bas (en dessous du seuil configuré)")
            boolean lowStock,

            @Schema(description = "Date de création")
            String createdAt,

            @Schema(description = "Date de dernière mise à jour")
            String updatedAt
    ) {}

    // ==================== STOCK ALERTS ====================

    public record LowStockAlertResponse(
            @Schema(description = "Seuil d'alerte configuré")
            int threshold,

            @Schema(description = "Nombre de produits en stock bas")
            int count,

            @Schema(description = "Liste des produits en stock bas")
            List<ProductResponse> products
    ) {}

    // ==================== STATISTIQUES ====================

    public record InventoryStatsResponse(
            @Schema(description = "Nombre total de produits")
            long totalProducts,

            @Schema(description = "Valeur totale de l'inventaire")
            BigDecimal totalInventoryValue,

            @Schema(description = "Nombre de produits en stock bas")
            long lowStockCount,

            @Schema(description = "Nombre de produits en rupture de stock")
            long outOfStockCount,

            @Schema(description = "Seuil d'alerte actuel")
            int lowStockThreshold
    ) {}
}
