package shop.collector.notifications.evenements;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Champs lus dans article.publie (publié par moderation). */
public record ArticlePublie(UUID articleId, String vendeurId, UUID categorieId, String categorie, String titre,
                            BigDecimal prix, Instant publieLe) {
}
