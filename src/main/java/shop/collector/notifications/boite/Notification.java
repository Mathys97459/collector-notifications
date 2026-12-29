package shop.collector.notifications.boite;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notification")
public class Notification {

    @Id
    private UUID id;

    @Column(name = "compte_id", nullable = false)
    private String compteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeNotification type;

    @Column(name = "article_id", nullable = false)
    private UUID articleId;

    @Column(nullable = false)
    private String message;

    @Column(name = "email_envoye", nullable = false)
    private boolean emailEnvoye;

    @Column(nullable = false)
    private boolean lue;

    @Column(name = "creee_le", nullable = false)
    private Instant creeeLe;

    protected Notification() {
    }

    public Notification(String compteId, TypeNotification type, UUID articleId, String message, Instant evenementLe) {
        this.id = UUID.randomUUID();
        this.compteId = compteId;
        this.type = type;
        this.articleId = articleId;
        this.message = message.length() > 300 ? message.substring(0, 300) : message;
        // Date de l'événement d'origine : deux rejeux du même événement donnent la même notification.
        this.creeeLe = evenementLe;
    }

    public void marquerEmailEnvoye() {
        this.emailEnvoye = true;
    }

    public void marquerLue() {
        this.lue = true;
    }

    public UUID getId() {
        return id;
    }

    public String getCompteId() {
        return compteId;
    }

    public TypeNotification getType() {
        return type;
    }

    public UUID getArticleId() {
        return articleId;
    }

    public String getMessage() {
        return message;
    }

    public boolean isEmailEnvoye() {
        return emailEnvoye;
    }

    public boolean isLue() {
        return lue;
    }

    public Instant getCreeeLe() {
        return creeeLe;
    }
}
