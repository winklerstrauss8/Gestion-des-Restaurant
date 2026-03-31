# GestionRestaurant

GestionRestaurant est une application de gestion de restaurant développée en Java Swing avec accès à une base de données via JDBC.

##  Objectif

Fournir une solution desktop pour gérer les catégories, produits, commandes, le stock, les utilisateurs et les statistiques de performance d’un restaurant.

##  Structure du projet

- `src/main/java/projet/entities` : entités métier (produit, commande, utilisateur, etc.)
- `src/main/java/projet/dao` : accès aux données (DAO)
- `src/main/java/projet/services` : logique métier et contrôleurs
- `src/main/java/projet/ui` : interfaces Swing et composants de l’application
- `src/main/java/projet/utils` : configuration DB, hachage de mots de passe, utilitaires
- `src/main/resources` : ressources statiques (icônes, props)
- `target/` : artefacts de construction Maven

##  Prérequis

- Java 11 / 17 / 21 (JDK)
- Apache Maven
- Serveur de base de données compatible (MySQL, MariaDB, SQLite, etc.)

##  Fonctionnalités principales

- Authentification sécurisée des utilisateurs
- Gestion des catégories et produits
- Gestion des commandes (création, modification, validation, statut)
- Suivi de stock (entrées/sorties, mouvements)
- Statistiques de ventes et des performances
- Historique des commandes
- Interface intuitive en Swing

##  Base de données

- Fichier : `database.sql`
- Principales tables : `utilisateurs`, `categories`, `produits`, `commandes`, `ligne_commande`, `mouvement_stock`, `statistiques`

##  Tests

- Ajouter ou exécuter des tests unitaires via Maven :

```bash
mvn test
```

##  Sécurité

- Stockage du mot de passe haché via `projet/utils/PasswordHasher.java`
- Requêtes SQL encapsulées dans les DAO pour éviter les injections (PreparedStatement)
