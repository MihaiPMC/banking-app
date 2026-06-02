CREATE TABLE IF NOT EXISTS clients (
    cnp VARCHAR(20) PRIMARY KEY,
    nume VARCHAR(100) NOT NULL,
    prenume VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    telefon VARCHAR(30) NOT NULL,
    data_nasterii DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
    iban VARCHAR(34) PRIMARY KEY,
    tip VARCHAR(20) NOT NULL,
    sold DOUBLE PRECISION NOT NULL,
    moneda VARCHAR(10) NOT NULL,
    titular_cnp VARCHAR(20) NOT NULL REFERENCES clients(cnp) ON DELETE CASCADE,
    data_deschidere DATE NOT NULL,
    comision_lunar DOUBLE PRECISION,
    dobanda_anuala DOUBLE PRECISION,
    limita_credit DOUBLE PRECISION,
    dobanda_credit DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS cards (
    numar_card VARCHAR(20) PRIMARY KEY,
    tip VARCHAR(20) NOT NULL,
    cvv VARCHAR(4) NOT NULL,
    data_expirare DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    iban VARCHAR(34) NOT NULL REFERENCES accounts(iban) ON DELETE CASCADE,
    limita_card DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS bank_transactions (
    id VARCHAR(40) PRIMARY KEY,
    suma DOUBLE PRECISION NOT NULL,
    data_ora TIMESTAMP NOT NULL,
    tip VARCHAR(30) NOT NULL,
    cont_sursa_iban VARCHAR(34) NOT NULL REFERENCES accounts(iban) ON DELETE CASCADE,
    cont_destinatie_iban VARCHAR(34) REFERENCES accounts(iban) ON DELETE SET NULL,
    descriere VARCHAR(255) NOT NULL
);
