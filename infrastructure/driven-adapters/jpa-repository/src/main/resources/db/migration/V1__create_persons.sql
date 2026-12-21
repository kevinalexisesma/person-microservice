CREATE TABLE persons (
    id                BIGINT GENERATED ALWAYS AS IDENTITY,
    identity_document VARCHAR(20)  NOT NULL,
    name              VARCHAR(100) NOT NULL,
    email             VARCHAR(100) NOT NULL,
    CONSTRAINT pk_persons PRIMARY KEY (id),
    CONSTRAINT uk_persons_identity_document UNIQUE (identity_document)
);
