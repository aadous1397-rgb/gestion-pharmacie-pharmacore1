# PharmaCore — Gestion d'officine

Application desktop Java (Swing + FlatLaf) de gestion de pharmacie connectée à une base de données MySQL.

## Fonctionnalités principales
- **Authentification & Sécurité** : connexion des utilisateurs (`ADMIN` / `VENDEUR`) avec journal d'activité (`journal_activite`).
- **Tableau de bord** : indicateurs clés (médicaments, clients, fournisseurs, ventes, chiffre d'affaires, recette du jour) et alertes de stock / péremption.
- **Point de vente (POS)** : gestion du panier, calcul des montants, historique des ventes et annulation avec restauration automatique du stock.
- **Gestion des médicaments & stock** : ajout, modification, suppression et suivi des quantités en stock.
- **Approvisionnement** : enregistrement des entrées de stock auprès des fournisseurs (`approvisionnement`).
- **Administration & Sauvegarde** : gestion des clients, fournisseurs, utilisateurs et exportation de sauvegarde `.SQL`.

## Stack technique
- **Langage & UI** : Java, Swing, FlatLaf (`FlatLightLaf`)
- **Base de données** : MySQL (JDBC)
- **Outils** : IntelliJ IDEA, Git & GitHub

## Installation rapide
1. Cloner le dépôt :
   ```bash
   git clone [https://github.com/aadous1397-rgb/gestion-pharmacie-pharmacore.git](https://github.com/aadous1397-rgb/gestion-pharmacie-pharmacore.git)
