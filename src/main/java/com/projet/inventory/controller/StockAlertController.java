package com.projet.inventory.controller;

import com.projet.inventory.dto.InventoryDto;
import com.projet.inventory.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Alertes & Statistiques", description = "Surveillance des stocks et tableau de bord de l'inventaire")
public class StockAlertController {

    private final ProductService productService;

    public StockAlertController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/alerts/low-stock")
    @Operation(
        summary = "Alertes de stock bas",
        description = """
            Retourne tous les produits dont la quantité en stock est inférieure ou égale au seuil configuré.
            
            Le seuil est défini par `app.inventory.low-stock-threshold` dans `application.properties` (défaut : **5 unités**).
            
            Le champ `lowStock: true` est également présent dans chaque réponse produit individuelle.
            """
    )
    @ApiResponse(responseCode = "200", description = "Liste des produits en stock bas")
    public ResponseEntity<InventoryDto.LowStockAlertResponse> getLowStockAlerts() {
        return ResponseEntity.ok(productService.getLowStockAlerts());
    }

    @GetMapping("/alerts/out-of-stock")
    @Operation(
        summary = "Produits en rupture de stock",
        description = "Retourne tous les produits dont la quantité en stock est exactement 0."
    )
    @ApiResponse(responseCode = "200", description = "Liste des produits en rupture de stock")
    public ResponseEntity<List<InventoryDto.ProductResponse>> getOutOfStockProducts() {
        return ResponseEntity.ok(productService.getOutOfStockProducts());
    }

    @GetMapping("/stats")
    @Operation(
        summary = "Statistiques de l'inventaire",
        description = """
            Retourne un tableau de bord de l'inventaire comprenant :
            - Nombre total de produits
            - Valeur totale de l'inventaire (somme de prix × quantité)
            - Nombre de produits en stock bas
            - Nombre de produits en rupture de stock
            - Seuil d'alerte actuel
            """
    )
    @ApiResponse(responseCode = "200", description = "Statistiques de l'inventaire")
    public ResponseEntity<InventoryDto.InventoryStatsResponse> getInventoryStats() {
        return ResponseEntity.ok(productService.getStats());
    }
}
