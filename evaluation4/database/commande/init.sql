-- Base du commande-service : unishop_commandes (créée par Docker via MYSQL_DATABASE)
-- Aucune clé étrangère vers Produit : le produit appartient au catalogue-service.
-- On garde seulement son identifiant, son nom et son prix au moment de la commande.
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS Client (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Commande (
  id INT PRIMARY KEY AUTO_INCREMENT,
  client_id INT NOT NULL,
  date_commande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',   -- EN_ATTENTE, CONFIRMEE, ANNULEE
  montant_total DECIMAL(10,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_commande_client FOREIGN KEY (client_id) REFERENCES Client(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS LigneCommande (
  commande_id INT NOT NULL,
  produit_id INT NOT NULL,            -- identifiant du produit dans le catalogue-service (pas de FK)
  nom_produit VARCHAR(120) NOT NULL,  -- copie du nom au moment de la commande
  quantite INT NOT NULL,
  prix_unitaire DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (commande_id, produit_id),
  CONSTRAINT fk_ligne_commande FOREIGN KEY (commande_id) REFERENCES Commande(id),
  CONSTRAINT chk_ligne_quantite CHECK (quantite > 0)
) ENGINE=InnoDB;
