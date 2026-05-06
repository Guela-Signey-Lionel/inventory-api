# API de Gestion d'un Inventaire de Produits

> Projet 5 — Spring Boot 3.3.0 | Java 21 | PostgreSQL | Spring Data JPA | Lombok | Swagger UI

---

## Prérequis

| Outil | Version minimale |
|-------|-----------------|
| Java JDK | 21 |
| Maven | 3.8+ |
| Docker & Docker Compose | 24+ |

---

## Installation & Démarrage

### Étape 1 — Démarrer PostgreSQL

```bash
docker-compose up -d
```

### Étape 2 — Lancer l'API

```bash
mvn spring-boot:run
```

L'API démarre sur **http://localhost:8080**

Au premier démarrage, 10 produits de démonstration sont insérés automatiquement :
- 5 produits en stock normal
- 3 produits en **stock bas** (≤ 5 unités) ⚠️
- 2 produits en **rupture de stock** (0 unité) ❌

---

## Documentation & Tests — Swagger UI

```
http://localhost:8080/swagger-ui.html
```

---

## Endpoints de l'API

### Produits

| Méthode | URL | Description |
|---------|-----|-------------|
| `POST` | `/api/products` | Créer un produit |
| `GET` | `/api/products` | Lister tous les produits |
| `GET` | `/api/products?name=laptop` | Rechercher par nom |
| `GET` | `/api/products?category=INFORMATIQUE` | Filtrer par catégorie |
| `GET` | `/api/products/{id}` | Obtenir un produit par ID |
| `PUT` | `/api/products/{id}` | Mettre à jour un produit |
| `DELETE` | `/api/products/{id}` | Supprimer un produit |
| `PATCH` | `/api/products/{id}/stock` | Ajuster le stock (+/-) |

### Alertes & Statistiques

| Méthode | URL | Description |
|---------|-----|-------------|
| `GET` | `/api/inventory/alerts/low-stock` | 🔴 Produits en stock bas (≤ seuil) |
| `GET` | `/api/inventory/alerts/out-of-stock` | ❌ Produits en rupture de stock |
| `GET` | `/api/inventory/stats` | 📊 Tableau de bord de l'inventaire |

---

## Système d'alerte stock bas

Le seuil d'alerte est **configurable** dans `application.properties` :

```properties
app.inventory.low-stock-threshold=5
```

Modifier cette valeur sans recompiler, puis redémarrer l'API.

### Comment détecter un stock bas

**Option 1 — Endpoint dédié :**
```
GET /api/inventory/alerts/low-stock
```

Réponse :
```json
{
  "threshold": 5,
  "count": 3,
  "products": [
    {
      "id": 6,
      "name": "Souris sans fil Logitech MX Master 3",
      "quantityInStock": 4,
      "lowStock": true,
      ...
    }
  ]
}
```

**Option 2 — Champ `lowStock` dans chaque réponse produit :**
```json
{
  "id": 6,
  "name": "Souris sans fil Logitech MX Master 3",
  "price": 38000.00,
  "quantityInStock": 4,
  "lowStock": true,
  ...
}
```

---

## Exemples de requêtes

### Créer un produit
```json
POST /api/products
{
  "name": "Clé USB 64 Go",
  "description": "Clé USB 3.0 haute vitesse",
  "price": 5000.00,
  "quantityInStock": 100,
  "category": "INFORMATIQUE",
  "sku": "USB-64GO-001"
}
```

### Ajuster le stock — Retrait (vente)
```json
PATCH /api/products/1/stock
{
  "quantity": -5,
  "reason": "Vente en magasin"
}
```

### Ajuster le stock — Ajout (réapprovisionnement)
```json
PATCH /api/products/1/stock
{
  "quantity": 50,
  "reason": "Réapprovisionnement fournisseur"
}
```

### Statistiques de l'inventaire
```
GET /api/inventory/stats
```

Réponse :
```json
{
  "totalProducts": 10,
  "totalInventoryValue": 14250000.00,
  "lowStockCount": 3,
  "outOfStockCount": 2,
  "lowStockThreshold": 5
}
```

---

## Gestion des erreurs

| Code HTTP | Cause |
|-----------|-------|
| `400` | Données invalides (prix négatif, quantité manquante, etc.) |
| `404` | Produit introuvable |
| `409` | SKU déjà utilisé par un autre produit |
| `422` | Stock insuffisant pour le retrait demandé |

**Exemple — Stock insuffisant :**
```json
{
  "status": 422,
  "message": "Stock insuffisant pour 'Souris sans fil' : 10 demandé(s), 4 disponible(s).",
  "timestamp": "2025-04-15T10:30:00"
}
```

---

## Catégories disponibles

`ELECTRONIQUE` · `ALIMENTAIRE` · `VETEMENT` · `MOBILIER` · `INFORMATIQUE` · `SPORT` · `SANTE` · `AUTRE`

---

## Architecture du projet (MVC)

```
src/main/java/com/projet/inventory/
├── controller/        → ProductController, StockAlertController
├── service/           → ProductService (logique métier + alertes)
├── repository/        → ProductRepository (requêtes @Query)
├── entity/            → Product
├── dto/               → InventoryDto (Java records)
├── enums/             → Category
├── exception/         → ProductNotFoundException, SkuAlreadyExistsException,
│                         InsufficientStockException, GlobalExceptionHandler
└── config/            → OpenApiConfig, DataSeeder
```

---

## Configuration de la base de données

| Paramètre | Valeur |
|-----------|--------|
| Hôte | `localhost` |
| Port | `5432` |
| Base de données | `inventory_db` |
| Utilisateur | `inventory_user` |
| Mot de passe | `inventory_pass` |

---

## Arrêter les services

```bash
docker-compose down        # Arrêter PostgreSQL
docker-compose down -v     # Arrêter + supprimer les données (reset complet)
```

---

## Stack Technologique

- **Java 21**
- **Spring Boot 3.3.0**
- **Spring Data JPA** (persistance + requêtes @Query)
- **PostgreSQL 16** (base de données)
- **Lombok** (réduction du boilerplate)
- **SpringDoc OpenAPI 2.5.0** (Swagger UI)
- **Docker Compose** (environnement PostgreSQL)
