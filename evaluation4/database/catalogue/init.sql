-- Base du catalogue-service : unishop_catalogue (créée par Docker via MYSQL_DATABASE)
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS Produit (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(120) NOT NULL,
  description TEXT,
  prix DECIMAL(10,2) NOT NULL,
  categorie VARCHAR(80) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_produit_prix CHECK (prix >= 0),
  CONSTRAINT chk_produit_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

INSERT INTO Produit (nom, description, prix, categorie, stock) VALUES
 ('Ordinateur portable', 'Ordinateur portable pour les études et le développement.', 1899.00, 'Informatique', 12),
 ('Souris sans fil', 'Souris sans fil avec récepteur USB.', 49.90, 'Accessoires', 40),
 ('Clavier USB', 'Clavier USB AZERTY.', 69.00, 'Accessoires', 25),
 ('Casque audio', 'Casque audio filaire avec microphone.', 119.50, 'Audio', 18);
