package shop.collector.notifications;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import shop.collector.notifications.evenements.Topics;

/**
 * Test d'intégration du service : application complète, base H2 en mode PostgreSQL
 * et broker Kafka embarqué. Tous les tests partagent le même contexte.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 1, topics = {
    Topics.ARTICLE_PUBLIE, Topics.PRIX_MODIFIE, Topics.PREFERENCES_MODIFIEES
})
public @interface TestDeService {
}
