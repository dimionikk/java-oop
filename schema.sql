CREATE TABLE IF NOT EXISTS employees (
    id              SERIAL PRIMARY KEY,
    type            VARCHAR(30)      NOT NULL,
    name            VARCHAR(100)     NOT NULL,
    position        VARCHAR(20)      NOT NULL,
    age             INTEGER          NOT NULL,
    salary          DOUBLE PRECISION NOT NULL,
    email           VARCHAR(100)     NOT NULL,
    contract_months INTEGER,
    bonus           DOUBLE PRECISION,
    university      VARCHAR(100),
    team_size       INTEGER
);