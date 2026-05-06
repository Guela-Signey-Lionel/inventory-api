package com.projet.inventory.controller;

import com.projet.inventory.dto.InventoryDto;
import com.projet.inventory.enums.Category;
import com.projet.inventory.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Produits", description = "CRUD de l'inventaire de produits")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @Operation(
        summary = "Créer un produit",
        description = "Ajoute un nouveau produit à l'inventaire. Un SKU unique peut être fourni pour identifier le produit."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "SKU déjà utilisé")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Données du produit",
        required = true,
        content = @Content(
            schema = @Schema(implementation = InventoryDto.CreateProductRequest.class),
            examples = {
                @ExampleObject(
                    name = "Laptop",
                    summary = "Création d'un laptop",
                    value = """
                        {
                          "name": "Laptop Dell XPS 15",
                          "description": "Ordinateur portable haute performance",
                          "price": 850000.00,
                          "quantityInStock": 10,
                          "category": "INFORMATIQUE",
                          "sku": "DELL-XPS15-2025"
                        }
                        """
                ),
                @ExampleObject(
                    name = "Stock bas",
                    summary = "Produit avec stock bas (déclenche une alerte)",
                    value = """
                        {
                          "name": "Souris sans fil",
                          "description": "Souris ergonomique Bluetooth",
                          "price": 15000.00,
                          "quantityInStock": 3,
                          "category": "INFORMATIQUE",
                          "sku": "SOURIS-BT-001"
                        }
                        """
                )
            }
        )
    )
    public ResponseEntity<InventoryDto.ProductResponse> createProduct(
            @Valid @RequestBody InventoryDto.CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @GetMapping
    @Operation(
        summary = "Lister tous les produits",
        description = "Retourne tous les produits triés par nom. Filtrage optionnel par nom ou catégorie."
    )
    @ApiResponse(responseCode = "200", description = "Liste des produits retournée")
    public ResponseEntity<List<InventoryDto.ProductResponse>> getAllProducts(
            @Parameter(description = "Recherche par nom (partielle, insensible à la casse)")
            @RequestParam(required = false) String name,

            @Parameter(description = "Filtrer par catégorie")
            @RequestParam(required = false) Category category) {
        return ResponseEntity.ok(productService.getAllProducts(name, category));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un produit par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable")
    })
    public ResponseEntity<InventoryDto.ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Mettre à jour un produit",
        description = "Modifie les informations d'un produit. Seuls les champs fournis sont mis à jour."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit mis à jour"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable"),
            @ApiResponse(responseCode = "409", description = "SKU déjà utilisé par un autre produit")
    })
    public ResponseEntity<InventoryDto.ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestBody InventoryDto.UpdateProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un produit", description = "Supprime définitivement un produit de l'inventaire.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable")
    })
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    @Operation(
        summary = "Ajuster le stock d'un produit",
        description = """
            Ajoute ou retire des unités du stock d'un produit.
            - Valeur **positive** : ajout de stock (réapprovisionnement)
            - Valeur **négative** : retrait de stock (vente, casse, etc.)
            
            Une erreur 422 est retournée si le retrait dépasse le stock disponible.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock ajusté"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable"),
            @ApiResponse(responseCode = "422", description = "Stock insuffisant pour le retrait demandé")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        content = @Content(examples = {
            @ExampleObject(name = "Retrait (vente)", value = """
                { "quantity": -2, "reason": "Vente en magasin" }
                """),
            @ExampleObject(name = "Ajout (réappro)", value = """
                { "quantity": 50, "reason": "Réapprovisionnement fournisseur" }
                """)
        })
    )
    public ResponseEntity<InventoryDto.ProductResponse> adjustStock(
            @PathVariable Long id,
            @Valid @RequestBody InventoryDto.AdjustStockRequest request) {
        return ResponseEntity.ok(productService.adjustStock(id, request));
    }
}
