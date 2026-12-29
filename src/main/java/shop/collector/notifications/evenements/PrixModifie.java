package shop.collector.notifications.evenements;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Champs lus dans article.prix-modifie (publié par articles). */
public record PrixModifie(UUID articleId, String vendeurId, String titre, BigDecimal ancienPrix,
                          BigDecimal nouveauPrix, Instant modifieLe) {
}
