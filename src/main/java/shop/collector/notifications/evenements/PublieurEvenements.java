package shop.collector.notifications.evenements;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

/**
 * Publie et lit les événements métier au format JSON.
 * La clé (identifiant de l'article ou du compte) garantit l'ordre des événements d'un même objet.
 * Aucun type Java dans les en-têtes : un outil externe (antifraude achetée par exemple)
 * lit les événements sans dépendre de ce code.
 */
@Component
public class PublieurEvenements {

    private static final Logger LOG = LoggerFactory.getLogger(PublieurEvenements.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public PublieurEvenements(KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    public void publier(String topic, String cle, Object evenement) {
        kafka.send(topic, cle, json.writeValueAsString(evenement)).join();
        LOG.info("Événement publié sur {} (clé {})", topic, cle);
    }

    public <T> T lire(String contenu, Class<T> type) {
        return json.readValue(contenu, type);
    }
}
