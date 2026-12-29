package shop.collector.notifications.boite;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import shop.collector.notifications.abonnes.Abonne;

/** Dépose une notification dans l'espace personnel et l'envoie par email si l'abonné l'a demandé. */
@Component
public class Distributeur {

    private final NotificationRepository notifications;
    private final EnvoiEmail email;
    private final MeterRegistry metriques;

    public Distributeur(NotificationRepository notifications, EnvoiEmail email, MeterRegistry metriques) {
        this.notifications = notifications;
        this.email = email;
        this.metriques = metriques;
    }

    public void distribuer(Abonne abonne, TypeNotification type, UUID articleId, String message, Instant evenementLe) {
        if (notifications.existsByCompteIdAndTypeAndArticleIdAndCreeeLe(abonne.getCompteId(), type, articleId, evenementLe)) {
            return;
        }
        Notification notification = notifications.save(
            new Notification(abonne.getCompteId(), type, articleId, message, evenementLe));
        if (abonne.veutDesEmails()) {
            email.envoyer(abonne.getEmail(), "Collector : " + message, message);
            notification.marquerEmailEnvoye();
        }
        // Délai entre l'événement métier et la notification (critère : moins de 5 s).
        Timer.builder("notifications.delai").tag("type", type.name()).publishPercentiles(0.5, 0.95)
            .register(metriques).record(Duration.between(evenementLe, Instant.now()));
    }
}
