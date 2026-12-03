CREATE DATABASE GameStore
GO

USE GameStore
GO

CREATE TABLE Games
(
    id INT PRIMARY KEY,
    title VARCHAR(100),
    genre VARCHAR(50),
    platform VARCHAR(50),
    price DECIMAL(10,2),
    qty INT
)
GO

INSERT INTO Games
VALUES (1, 'Minecraft', 'Sandbox', 'PC', 29.99, 15)

INSERT INTO Games
VALUES (2, 'GTA V', 'Action', 'PC', 39.99, 10)

INSERT INTO Games
VALUES (3, 'The Sims 4', 'Simulation', 'PC', 19.99, 8)

INSERT INTO Games
VALUES (4, 'Elden Ring', 'RPG', 'PS5', 59.99, 5)

INSERT INTO Games
VALUES (5, 'Red Dead Redemption 2', 'Adventure', 'PC', 49.99, 12)

INSERT INTO Games
VALUES (6, 'Cyberpunk 2077', 'RPG', 'PC', 49.99, 7)

INSERT INTO Games
VALUES (7, 'God of War Ragnarok', 'Action', 'PS5', 69.99, 6)

INSERT INTO Games
VALUES (8, 'League of Legends', 'MOBA', 'PC', 0.00, 10)

INSERT INTO Games
VALUES (9, 'Resident Evil 4', 'Horror', 'PS5', 39.99, 4)

INSERT INTO Games
VALUES (10, 'Super Mario Odyssey', 'Platformer', 'Nintendo Switch', 49.99, 11)
GO

USE GameStore
GO

SELECT * FROM Games
GO