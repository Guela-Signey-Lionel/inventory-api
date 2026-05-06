package com.projet.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Gestion d'un Inventaire de Produits")
                        .description("""
                                API REST pour gérer un inventaire de produits avec suivi des stocks.
                                
                                **Fonctionnalités principales :**
                                - CRUD complet des produits (nom, prix, stock, catégorie, SKU)
                                - Ajustement du stock avec motif (vente, réapprovisionnement, casse...)
                                - **Alerte stock bas** : détecte automatiquement les produits sous le seuil (défaut : 5 unités)
                                - Produits en rupture de stock (quantité = 0)
                                - Statistiques de l'inventaire (valeur totale, compteurs)
                                
                                **Catégories disponibles :**
                                `ELECTRONIQUE`, `ALIMENTAIRE`, `VETEMENT`, `MOBILIER`, `INFORMATIQUE`, `SPORT`, `SANTE`, `AUTRE`
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Projet 5 - Spring Boot")
                                .email("contact@exemple.com")));
    }
}
