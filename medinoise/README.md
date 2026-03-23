# 🥐 La Médinoise — Application Multi-Caisse
### Boulangerie · Pâtisserie · Dakar, Sénégal

Application desktop JavaFX de gestion de caisse pour La Médinoise,
boulangerie-pâtisserie sénégalaise. Système multi-caisse avec paiements
mobiles (Wave, Orange Money, Free Money).

---

## 🗂 Architecture du Projet

```
medinoise-caisse/
├── sql/
│   └── schema.sql              ← Schéma PostgreSQL + données initiales
├── src/main/
│   ├── java/sn/medinoise/caisse/
│   │   ├── MainApp.java         ← Point d'entrée
│   │   ├── config/
│   │   │   └── DatabaseConfig.java   ← Pool HikariCP
│   │   ├── model/
│   │   │   ├── Utilisateur.java
│   │   │   ├── Caisse.java
│   │   │   ├── SessionCaisse.java
│   │   │   ├── Produit.java
│   │   │   ├── Vente.java
│   │   │   └── LigneTicket.java
│   │   ├── dao/
│   │   │   ├── UtilisateurDAO.java
│   │   │   ├── ProduitDAO.java
│   │   │   ├── VenteDAO.java
│   │   │   └── CaisseDAO.java
│   │   ├── controller/
│   │   │   ├── LoginController.java
│   │   │   ├── CaisseController.java
│   │   │   ├── PaiementController.java
│   │   │   └── RapportController.java
│   │   ├── service/
│   │   │   └── TicketService.java   ← Génération tickets thermiques
│   │   ├── session/
│   │   │   └── SessionManager.java  ← Singleton état session
│   │   └── util/
│   │       └── FormatUtil.java      ← Format FCFA
│   └── resources/
│       ├── db.properties            ← Config DB
│       ├── logback.xml
│       └── sn/medinoise/caisse/
│           ├── fxml/
│           │   ├── login.fxml
│           │   ├── caisse.fxml
│           │   ├── paiement.fxml
│           │   └── rapport.fxml
│           └── css/
│               └── medinoise.css    ← Thème complet
└── pom.xml
```

---

## ⚙️ Prérequis

| Outil | Version minimale |
|-------|-----------------|
| Java (JDK) | 17+ |
| Maven | 3.8+ |
| PostgreSQL | 14+ |
| JavaFX | 21 (inclus via Maven) |

---

## 🚀 Installation

### 1. Créer la base de données PostgreSQL

```sql
-- Se connecter à PostgreSQL (psql ou pgAdmin)
CREATE DATABASE medinoise_db
    WITH ENCODING='UTF8'
    LC_COLLATE='fr_SN.UTF-8'
    TEMPLATE=template0;

-- Optionnel (encodage simplifié)
CREATE DATABASE medinoise_db ENCODING='UTF8';
```

### 2. Exécuter le schéma

```bash
psql -U postgres -d medinoise_db -f sql/schema.sql
```

Ou via pgAdmin : ouvrir `sql/schema.sql` et exécuter.

### 3. Configurer la connexion

Éditer `src/main/resources/db.properties` :

```properties
db.url=jdbc:postgresql://localhost:5432/medinoise_db
db.username=postgres
db.password=VotreMotDePasse
```

### 4. Compiler et lancer

```bash
mvn clean javafx:run
```

Ou compiler un JAR exécutable :

```bash
mvn clean package
java -jar target/medinoise-caisse-1.0.0.jar
```

---

## 👤 Comptes par défaut

| Matricule | Mot de passe | Rôle |
|-----------|-------------|------|
| ADM001 | Admin@2024 | Administrateur |
| CAI001 | Admin@2024 | Caissier(ère) |
| CAI002 | Admin@2024 | Caissier(ère) |
| RES001 | Admin@2024 | Responsable Caisse |
| CPT001 | Admin@2024 | Comptable des Matières |
| ORD001 | Admin@2024 | Ordonnateur des Matières |
| MAG001 | Admin@2024 | Magasinier Fichiste |
| SRV001 | Admin@2024 | Service Demandeur |

> ⚠️ Changez tous les mots de passe en production !

---

## 🖥 Fonctionnalités — Application Caisse (v1.0)

### ✅ Implémentées

- **Authentification** par matricule/mot de passe (BCrypt)
- **Sélection de caisse** au login (C001, C002, C003)
- **Session caisse** (ouverture avec fond, fermeture)
- **Catalogue produits** avec grille de cartes visuelles
- **Filtrage par famille** (Pains, Pâtisseries, Viennoiseries, Boissons, Traiteur)
- **Recherche** par nom en temps réel
- **Scan code-barre**
- **Ticket interactif** (ajout, modification quantité, suppression)
- **Remise** globale en pourcentage
- **5 modes de paiement** : Espèces, Wave, Orange Money, Free Money, Crédit
- **Clavier numérique virtuel** (écran tactile)
- **Calcul monnaie** automatique
- **Sauvegarde transactionnelle** en base PostgreSQL
- **Rapport journalier** (CA, par mode de paiement, top produits)
- **Aperçu ticket thermique** (format 42 colonnes imprimante)
- **Notification toast** après chaque vente
- **Horloge en temps réel** dans la topbar
- **Gestion du stock** (indicateur de niveau)

### 🔜 Prochains modules

- [ ] Module Comptabilité des Matières (Ordonnateur)
- [ ] Module Magasin/Stock (Magasinier Fichiste)
- [ ] Bons de commande & livraison
- [ ] Export rapports PDF/Excel
- [ ] Gestion des retours/remboursements
- [ ] Tableau de bord multi-caisse en temps réel
- [ ] Intégration API Wave/Orange Money

---

## 🎨 Thème graphique

- **Palette** : Terre cuite (#C8522A), Brun profond (#3D2010), Or chaud (#E8A020), Ivoire (#FDF6EC)
- **Style** : Artisanal sénégalais chaleureux, professionnel
- **Responsive** : Optimisé écran 1280×800 et plus

---

## 📞 Support

Développé pour La Médinoise de Dakar, Sénégal.
Architecture extensible pour les 4 modules comptables.
