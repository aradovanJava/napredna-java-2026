CREATE TABLE IF NOT EXISTS knjiga (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    naslov         VARCHAR(200) NOT NULL,
    autor          VARCHAR(120) NOT NULL,
    godina_izdanja INT          NOT NULL,
    isbn           VARCHAR(20)
);
