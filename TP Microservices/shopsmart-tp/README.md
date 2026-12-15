# ShopSmart — projet de démarrage (TP microservices)

Trois projets Maven déjà configurés :

| Projet | Port | Rôle |
|---|---|---|
| product-service | 8081 | catalogue + réservation de stock (base `shopsmart_catalogue`) |
| order-service   | 8082 | commandes (base `shopsmart_commandes`), appelle product-service |
| gateway-service | 8080 | point d'entrée unique |

## Mise en route
1. Exécuter `shopsmart-mysql.sql` dans MySQL (compte root).
2. Importer les 3 dossiers dans votre IDE (projets Maven existants).
3. Chercher `TODO` dans le code : c'est tout ce qu'il y a à écrire.
4. Lancer dans l'ordre : product-service, order-service, gateway-service.
   Sans IDE : `cd product-service` puis `./mvnw spring-boot:run` (Windows : `mvnw.cmd spring-boot:run`).
5. Tester avec `tests.http` (tout passe par http://localhost:8080).

Tant qu'un TODO n'est pas fait, la méthode lève `UnsupportedOperationException`.
