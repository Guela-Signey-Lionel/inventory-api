package com.projet.inventory.exception;

public class SkuAlreadyExistsException extends RuntimeException {
    public SkuAlreadyExistsException(String sku) {
        super("Un produit avec le SKU '" + sku + "' existe déjà dans l'inventaire.");
    }
}
