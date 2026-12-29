-- US10 : articles suivis par un acheteur (intérêt pour un article précis).
CREATE TABLE suivi (
    compte_id     VARCHAR(64) NOT NULL,
    article_id    UUID        NOT NULL,
    suivi_depuis  TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (compte_id, article_id)
);
CREATE INDEX suivi_article ON suivi (article_id);
