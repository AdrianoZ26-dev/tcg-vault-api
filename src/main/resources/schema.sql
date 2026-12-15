-- Se ejecuta en cada arranque: solo crea las tablas que no existan
CREATE TABLE IF NOT EXISTS expansions (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    code         VARCHAR(50)  NOT NULL UNIQUE,
    game         VARCHAR(20)  NOT NULL,
    total_cards  INT          NOT NULL,
    release_date DATE,
    in_print     BOOLEAN      NOT NULL,
    imported     BOOLEAN      NOT NULL
);

-- El número no es UNIQUE: las importadas pueden traer varias versiones de la misma carta
CREATE TABLE IF NOT EXISTS cards (
    id           BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(255)  NOT NULL,
    card_number  INT           NOT NULL,
    rarity       VARCHAR(20)   NOT NULL,
    price        DECIMAL(10,2) NOT NULL,
    image_file   VARCHAR(255),
    expansion_id BIGINT        NOT NULL,
    FOREIGN KEY (expansion_id) REFERENCES expansions (id)
);

-- Ficha de cada carta. Al borrar la carta se borra sola
CREATE TABLE IF NOT EXISTS card_sheets (
    card_id BIGINT NOT NULL PRIMARY KEY,
    details JSON   NOT NULL,
    FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS translations (
    image_file  VARCHAR(255) NOT NULL PRIMARY KEY,
    translation JSON         NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    display_name  VARCHAR(50)  NOT NULL,
    favorite_game VARCHAR(20)  NOT NULL,
    mat           VARCHAR(20)  NOT NULL,
    avatar_url    VARCHAR(255),
    showcase      JSON         NOT NULL,
    role          VARCHAR(20)  NOT NULL
);

-- Qué cartas tiene cada usuario. Si no hay fila, le falta. Al borrar la cuenta o la carta se borra sola
CREATE TABLE IF NOT EXISTS owned_cards (
    id      BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    card_id BIGINT NOT NULL,
    UNIQUE (user_id, card_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (card_id) REFERENCES cards (id) ON DELETE CASCADE
);
