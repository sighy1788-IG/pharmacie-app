# Pharmacie App

Application de gestion d'une pharmacie : Java Swing + JDBC + MySQL (XAMPP).

## Lancer
1. Démarrer **MySQL** (et Apache) dans XAMPP.
2. Ouvrir phpMyAdmin (`http://localhost/phpmyadmin`) > onglet **Importer** > choisir `sql/pharmacie.sql` > Exécuter.
3. Ouvrir le dossier dans IntelliJ / Eclipse / NetBeans (projet Maven, Java 17+) et lancer `pharmacie.Main`.
   Ou en ligne de commande : `mvn compile exec:java`

Connexion MySQL par défaut (XAMPP) : `root` sans mot de passe, base `pharmacie`, port 3306.
Pour changer : `config/DBConnection.java` ou `-Ddb.url=... -Ddb.user=... -Ddb.password=...`

## Comptes de test
| Login        | Mot de passe |
|--------------|--------------|
| `admin`      | `admin123`   |
| `pharmacien` | `pharma123`  |

## Structure
- `config` : connexion JDBC
- `model` : classes métier (Medicament, Client, Fournisseur, Vente, Approvisionnement...)
- `dao` : accès aux données avec `PreparedStatement` (ventes et approvisionnements en transaction)
- `ui` : interface Swing (login, tableau de bord, médicaments, fournisseurs, clients, ventes, stocks)
- `util` : session, hachage SHA-256, exceptions, utilitaires Swing
