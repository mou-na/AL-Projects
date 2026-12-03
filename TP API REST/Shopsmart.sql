
USE shopsmart;
GO

SELECT name
FROM sys.tables
ORDER BY name;

SELECT COUNT(*) AS nombre_clients
FROM dbo.clients;

SELECT COUNT(*) AS nombre_produits
FROM dbo.produits;

SELECT COUNT(*) AS nombre_commandes
FROM dbo.commandes;

SELECT COUNT(*) AS nombre_lignes
FROM dbo.lignes_commande;

-- 1. Create the database if it does not exist
IF DB_ID(N'shopsmart') IS NULL
    CREATE DATABASE shopsmart;
GO

USE shopsmart;
GO

-- 2. Create the clients table
IF OBJECT_ID(N'dbo.clients', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.clients (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        nom NVARCHAR(100) NOT NULL,
        prenom NVARCHAR(100) NOT NULL,
        email NVARCHAR(150) NOT NULL,
        telephone NVARCHAR(20),
        CONSTRAINT uk_clients_email UNIQUE (email)
    );
END;
GO

-- 3. Create the produits table
IF OBJECT_ID(N'dbo.produits', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.produits (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        reference NVARCHAR(30) NOT NULL,
        nom NVARCHAR(150) NOT NULL,
        description NVARCHAR(500),
        prix DECIMAL(10,2) NOT NULL,
        stock INT NOT NULL,
        categorie NVARCHAR(50),
        CONSTRAINT uk_produits_reference UNIQUE (reference)
    );
END;
GO

-- 4. Create the commandes table
IF OBJECT_ID(N'dbo.commandes', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.commandes (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        date_commande DATETIME2 NOT NULL,
        statut NVARCHAR(20) NOT NULL,
        client_id BIGINT NOT NULL,
        CONSTRAINT fk_commandes_client
            FOREIGN KEY (client_id) REFERENCES dbo.clients(id)
    );
END;
GO

-- 5. Create the lignes_commande table
IF OBJECT_ID(N'dbo.lignes_commande', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.lignes_commande (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        commande_id BIGINT NOT NULL,
        produit_id BIGINT NOT NULL,
        quantite INT NOT NULL,
        prix_unitaire DECIMAL(10,2) NOT NULL,
        CONSTRAINT fk_lignes_commande
            FOREIGN KEY (commande_id) REFERENCES dbo.commandes(id),
        CONSTRAINT fk_lignes_produit
            FOREIGN KEY (produit_id) REFERENCES dbo.produits(id)
    );
END;
GO

-- 6. Insert demo clients
IF NOT EXISTS (SELECT 1 FROM dbo.clients)
BEGIN
    INSERT INTO dbo.clients (nom, prenom, email, telephone)
    VALUES
    (N'Ben Salah', N'Amine', N'amine.bensalah@mail.com', N'20111222'),
    (N'Trabelsi', N'Sarra', N'sarra.trabelsi@mail.com', N'21333444'),
    (N'Gharbi', N'Youssef', N'youssef.gharbi@mail.com', N'22555666'),
    (N'Mansouri', N'Ines', N'ines.mansouri@mail.com', N'23777888'),
    (N'Jebali', N'Karim', N'karim.jebali@mail.com', NULL),
    (N'Hamdi', N'Lina', N'lina.hamdi@mail.com', N'25999000');
END;

-- 7. Insert demo products
IF NOT EXISTS (SELECT 1 FROM dbo.produits)
BEGIN
    INSERT INTO dbo.produits
        (reference, nom, description, prix, stock, categorie)
    VALUES
    (N'LIV-001', N'Architecture logicielle', N'Manuel de référence', 45.00, 30, N'Livre'),
    (N'LIV-002', N'Java en pratique', N'Guide pour développeurs', 38.50, 25, N'Livre'),
    (N'SPO-001', N'Ballon de football', N'Taille 5, usage loisir', 29.90, 40, N'Sport'),
    (N'SPO-002', N'Tapis de yoga', N'Antidérapant, 6 mm', 24.00, 15, N'Sport'),
    (N'ELE-001', N'Clavier mécanique', N'Disposition AZERTY', 120.00, 12, N'Électronique'),
    (N'ELE-002', N'Souris sans fil', N'Batterie 12 mois', 35.00, 50, N'Électronique'),
    (N'MAI-001', N'Lampe de bureau', N'LED, intensité réglable', 42.00, 18, N'Maison'),
    (N'MAI-002', N'Tasse isotherme', N'350 ml, inox', 19.90, 60, N'Maison');
END;

-- 8. Insert demo orders
IF NOT EXISTS (SELECT 1 FROM dbo.commandes)
BEGIN
    INSERT INTO dbo.commandes (date_commande, statut, client_id)
    SELECT '2026-09-15T10:30:00', N'LIVREE', id
    FROM dbo.clients
    WHERE email = N'amine.bensalah@mail.com';

    INSERT INTO dbo.commandes (date_commande, statut, client_id)
    SELECT '2026-10-02T14:05:00', N'EN_ATTENTE', id
    FROM dbo.clients
    WHERE email = N'sarra.trabelsi@mail.com';
END;

-- 9. Insert demo order lines
IF NOT EXISTS (SELECT 1 FROM dbo.lignes_commande)
BEGIN
    INSERT INTO dbo.lignes_commande
        (commande_id, produit_id, quantite, prix_unitaire)
    SELECT c.id, p.id, 1, 45.00
    FROM dbo.commandes c
    CROSS JOIN dbo.produits p
    WHERE c.statut = N'LIVREE'
      AND p.reference = N'LIV-001';

    INSERT INTO dbo.lignes_commande
        (commande_id, produit_id, quantite, prix_unitaire)
    SELECT c.id, p.id, 2, 35.00
    FROM dbo.commandes c
    CROSS JOIN dbo.produits p
    WHERE c.statut = N'LIVREE'
      AND p.reference = N'ELE-002';

    INSERT INTO dbo.lignes_commande
        (commande_id, produit_id, quantite, prix_unitaire)
    SELECT c.id, p.id, 1, 29.90
    FROM dbo.commandes c
    CROSS JOIN dbo.produits p
    WHERE c.statut = N'EN_ATTENTE'
      AND p.reference = N'SPO-001';
END;
GO
