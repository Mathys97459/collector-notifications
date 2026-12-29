-- Copie locale des préférences (alimentée par compte.preferences-modifiees) et boîte de notifications.
CREATE TABLE abonne (
    compte_id        VARCHAR(64)  PRIMARY KEY,
    nouvel_article   BOOLEAN      NOT NULL,
    changement_prix  BOOLEAN      NOT NULL,
    par_email        BOOLEAN      NOT NULL,
    email            VARCHAR(254),
    modifie_le       TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE abonne_interet (
    compte_id    VARCHAR(64) NOT NULL REFERENCES abonne (compte_id) ON DELETE CASCADE,
    categorie_id UUID        NOT NULL,
    PRIMARY KEY (compte_id, categorie_id)
);
CREATE INDEX abonne_interet_categorie ON abonne_interet (categorie_id);

CREATE TABLE notification (
    id            UUID          PRIMARY KEY,
    compte_id     VARCHAR(64)   NOT NULL,
    type          VARCHAR(30)   NOT NULL,
    article_id    UUID          NOT NULL,
    message       VARCHAR(300)  NOT NULL,
    email_envoye  BOOLEAN       NOT NULL,
    lue           BOOLEAN       NOT NULL,
    creee_le      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT notification_unique UNIQUE (compte_id, type, article_id, creee_le)
);
CREATE INDEX notification_compte ON notification (compte_id, creee_le DESC);
