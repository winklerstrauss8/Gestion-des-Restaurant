# GestionRestaurant

GestionRestaurant est une application de gestion de restaurant développée en Java Swing avec accès à une base de données via JDBC.

## 🚀 Objectif

Fournir une solution desktop pour gérer les catégories, produits, commandes, le stock, les utilisateurs et les statistiques de performance d’un restaurant.

## 🗂️ Structure du projet

- `src/main/java/projet/entities` : entités métier (produit, commande, utilisateur, etc.)
- `src/main/java/projet/dao` : accès aux données (DAO)
- `src/main/java/projet/services` : logique métier et contrôleurs
- `src/main/java/projet/ui` : interfaces Swing et composants de l’application
- `src/main/java/projet/utils` : configuration DB, hachage de mots de passe, utilitaires
- `src/main/resources` : ressources statiques (icônes, props)
- `target/` : artefacts de construction Maven

## ⚙️ Prérequis

- Java 11 / 17 / 21 (JDK)
- Apache Maven
- Serveur de base de données compatible (MySQL, MariaDB, SQLite, etc.)

## 🛠️ Installation et exécution

1. Cloner le dépôt

```bash
git clone https://github.com/winklerstrauss8/Gestion-des-Restaurant.git
cd GestionRestaurant
```

2. Configurer la base de données

- Modifier `src/main/java/projet/utils/DatabaseConfig.java` avec les paramètres de connexion
- Exécuter `database.sql` pour créer les tables et insérer les jeux de données de base

3. Compiler et exécuter

```bash
mvn clean package
java -jar target/GestionRestaurant-1.0-SNAPSHOT.jar
```

> Si vous utilisez un IDE (IntelliJ/Eclipse/VsCode), exécuter `projet.Main`.

## 🧩 Fonctionnalités principales

- Authentification sécurisée des utilisateurs
- Gestion des catégories et produits
- Gestion des commandes (création, modification, validation, statut)
- Suivi de stock (entrées/sorties, mouvements)
- Statistiques de ventes et des performances
- Historique des commandes
- Interface intuitive en Swing

## 📝 Base de données

- Fichier : `database.sql`
- Principales tables : `utilisateurs`, `categories`, `produits`, `commandes`, `ligne_commande`, `mouvement_stock`, `statistiques`

## 🧪 Tests

- Ajouter ou exécuter des tests unitaires via Maven :

```bash
mvn test
```

## 🛡️ Sécurité

- Stockage du mot de passe haché via `projet/utils/PasswordHasher.java`
- Requêtes SQL encapsulées dans les DAO pour éviter les injections (PreparedStatement)

## 🛠️ Personnalisation

- Base de données : `DatabaseConfig.java`
- Thème UI : `projet/ui/Theme.java`
- Boutons personnalisés : `projet/ui/StyledButton.java`

## 📌 A améliorer

- Externaliser la configuration dans un fichier `application.properties`
- Ajouter des tests unitaires et d’intégration
- Ajouter gestion des exceptions centralisées
- Ajouter internationalisation (i18n)


