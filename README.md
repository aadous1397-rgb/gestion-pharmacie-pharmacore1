# PharmaCore — Gestion d'officine

Application desktop Java (Swing + FlatDarkLaf) de gestion de pharmacie connectée à une base de données relationnelle MySQL (`gestion_pharmacie`) via JDBC selon une architecture en couches (Pattern DAO).

## Fonctionnalités principales

* **Authentification & Sécurité** : connexion des utilisateurs (`ADMIN` / `VENDEUR`) avec journal d'activité (`journal_activite`).
* **Tableau de bord** : indicateurs clés en temps réel (médicaments, clients, fournisseurs, ventes, chiffre d'affaires, recette du jour), graphiques `Graphics2D` et alertes de stock critique / péremption.
* **Point de vente (POS)** : gestion du panier, scan/saisie code-barres EAN-13, calcul des remises / TVA / monnaie, ticket imprimable (`TicketPaperPanel`), historique des ventes et annulation transactionnelle avec restauration automatique du stock.
* **Gestion des médicaments & stock** : opérations CRUD complètes, recherche multicritère, génération d'étiquettes/codes EAN-13, export CSV et suivi des quantités et dates d'expiration.
* **Approvisionnement** : enregistrement des réceptions de stock auprès des fournisseurs (`approvisionnement`) avec mise à jour automatique des quantités.
* **Administration & Sauvegarde** : gestion des clients, fournisseurs, utilisateurs et exportation d'une sauvegarde complète de la base au format `.SQL`.

## Stack technique

* **Langage & UI** : Java, Swing, `FlatDarkLaf`, `Graphics2D`
* **Base de données** : MySQL (`gestion_pharmacie`) via JDBC (`PreparedStatement`, transactions `commit` / `rollback`)
* **Outils** : IntelliJ IDEA, Git & GitHub

## Installation rapide

1. Cloner le dépôt :

```bash
git clone [https://github.com/aadous1397-rgb/gestion-pharmacie-pharmacore1.git](https://github.com/aadous1397-rgb/gestion-pharmacie-pharmacore1.git)
```

2. Créer et importer la base de données MySQL (`gestion_pharmacie`) puis vérifier les paramètres de connexion dans la classe `ConnexionDB.java`.
3. Ouvrir le projet dans **IntelliJ IDEA**, ajouter le driver MySQL Connector/J et la bibliothèque **FlatLaf** au classpath, puis exécuter la classe principale (`Main` / `LoginFrame`).

### Identifiants de démonstration
* **Identifiant** : `Abdelhamid`
* **Mot de passe** : `admin123`
