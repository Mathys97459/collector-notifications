package shop.collector.notifications.suivis;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Un acheteur suit un article : il sera prévenu de ses changements de prix. */
@Entity
@Table(name = "suivi")
public class Suivi {

    @Embeddable
    public record Cle(@Column(name = "compte_id") String compteId, @Column(name = "article_id") UUID articleId)
        implements Serializable {
    }

    @EmbeddedId
    private Cle cle;

    @Column(name = "suivi_depuis", nullable = false)
    private Instant suiviDepuis;

    protected Suivi() {
    }

    public Suivi(String compteId, UUID articleId) {
        this.cle = new Cle(compteId, articleId);
        this.suiviDepuis = Instant.now();
    }

    public String getCompteId() {
        return cle.compteId();
    }

    public UUID getArticleId() {
        return cle.articleId();
    }

    public Instant getSuiviDepuis() {
        return suiviDepuis;
    }
}
