package shop.collector.notifications.boite;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

/**
 * Hypothèse du POC : l'email est simulé (journal + compteur), sans serveur SMTP.
 * L'adresse est masquée dans les journaux.
 */
@Component
public class EnvoiEmailSimule implements EnvoiEmail {

    private static final Logger LOG = LoggerFactory.getLogger(EnvoiEmailSimule.class);

    private final Counter envois;

    public EnvoiEmailSimule(MeterRegistry metriques) {
        this.envois = Counter.builder("notifications.emails.envoyes").description("Emails simulés").register(metriques);
    }

    @Override
    public void envoyer(String destinataire, String sujet, String texte) {
        envois.increment();
        LOG.info("Email simulé vers {} : {}", masquer(destinataire), sujet);
    }

    static String masquer(String email) {
        int arobase = email.indexOf('@');
        return arobase <= 1 ? "***" : email.charAt(0) + "***" + email.substring(arobase);
    }
}
