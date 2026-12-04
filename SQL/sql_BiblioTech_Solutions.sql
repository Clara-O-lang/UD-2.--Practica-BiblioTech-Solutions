CREATE DATABASE biblioteca;


CREATE TABLE autors(
	id INT PRIMARY KEY NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    nacionalitat VARCHAR(100) DEFAULT 'Desconeguda'
);

CREATE TABLE llibres(
	id INT PRIMARY KEY NOT NULL UNIQUE,
    titol VARCHAR(100),
	estat VARCHAR(20) DEFAULT 'Disponible',
    ISBN INT NOT NULL UNIQUE,
    any_publicacio INT,
    id_autor INT NOT NULL,
    FOREIGN KEY (id_autor) REFERENCES autors(id)
);

CREATE TABLE usuaris(
	id INT PRIMARY KEY NOT NULL UNIQUE,
    nom VARCHAR(100),
    correu VARCHAR(100) NOT NULL UNIQUE,
    data_registre DATE DEFAULT (CURRENT_DATE),
    data_naixement DATE NOT NULL
);  

CREATE TABLE prestecs(
	id INT PRIMARY KEY NOT NULL UNIQUE,
    data DATE DEFAULT (CURRENT_DATE),
    estat VARCHAR(100) CHECK (estat IN ('Actiu','Retornat','Retardat')) DEFAULT 'Actiu',
    id_usuari INT NOT NULL,
    FOREIGN KEY (id_usuari) REFERENCES usuaris(id)
);  

CREATE TABLE detalls_prestec(
    id_prestec INT NOT NULL,
    id_llibre INT NOT NULL,
    data_devolucio_prevista DATE,
    data_devolucio DATE NOT NULL,
    PRIMARY KEY (id_prestec, id_llibre),
    FOREIGN KEY (id_prestec) REFERENCES prestecs(id),
    FOREIGN KEY (id_llibre) REFERENCES llibres(id)
); 

CREATE TABLE historic_moviments(
	id INT PRIMARY KEY AUTO_INCREMENT UNIQUE,
    id_llibre INT NOT NULL,
    tipus VARCHAR(100) NOT NULL,
    data TIMESTAMP DEFAULT (CURRENT_TIMESTAMP)
);



DELIMITER //
CREATE TRIGGER comprovar_any
BEFORE INSERT ON llibres
FOR EACH ROW
BEGIN
	IF NEW.any_publicacio > YEAR(CURDATE()) THEN
		SIGNAL SQLSTATE '45000'
		SET MESSAGE_TEXT = "L'any de publicació no pot ser del futur";
    END IF;

END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER comprovar_edat
BEFORE INSERT ON usuaris
FOR EACH ROW
BEGIN
	IF NEW.data_naixement > DATE_SUB(CURDATE(), INTERVAL 18 YEAR) THEN
		SIGNAL SQLSTATE '45000'
		SET MESSAGE_TEXT = "L'usuari ha de ser major d'edat";
    END IF;
END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER comprovar_devolucio
BEFORE INSERT ON detalls_prestec
FOR EACH ROW
BEGIN
	IF NEW.data_devolucio < (
		SELECT data
        FROM prestecs p
        WHERE NEW.id_prestec = p.id
    ) THEN
		SIGNAL SQLSTATE '45000'
		SET MESSAGE_TEXT = "El llibre no pot ser retornat abans del prestec";
    END IF;

END //
DELIMITER ;


DELIMITER //
CREATE TRIGGER evitar_modificacio
BEFORE UPDATE ON historic_moviments
FOR EACH ROW
BEGIN
	SIGNAL SQLSTATE '45000'
	SET MESSAGE_TEXT = "No es pot modificar l'historic de moviments";
END //
DELIMITER ;


DELIMITER //
CREATE TRIGGER evitar_eliminacio
BEFORE DELETE ON historic_moviments
FOR EACH ROW
BEGIN
	SIGNAL SQLSTATE '45000'
	SET MESSAGE_TEXT = "No es pot eliminar l'historic de moviments";
END //
DELIMITER ;


DELIMITER //
CREATE TRIGGER comprovar_disponibilitat
BEFORE INSERT ON detalls_prestec
FOR EACH ROW
BEGIN
	DECLARE estat VARCHAR(100);
    
    SELECT l.estat INTO estat
    FROM llibres l
    WHERE NEW.id_llibre = l.id;
	
    IF estat = 'No disponible' THEN
		SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'El llibre no esta disponible';
	END IF;
END //
DELIMITER ;
