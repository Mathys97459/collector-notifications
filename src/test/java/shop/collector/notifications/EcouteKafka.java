package shop.collector.notifications;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;

/** Lit un topic du broker embarqué pour vérifier les événements publiés par le service. */
public final class EcouteKafka {

    private EcouteKafka() {
    }

    public static Optional<String> attendre(EmbeddedKafkaBroker broker, String topic, String cle) {
        return attendre(broker, topic, cle, 15);
    }

    public static Optional<String> attendre(EmbeddedKafkaBroker broker, String topic, String cle, int secondes) {
        Map<String, Object> config = Map.of(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
            ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID(),
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        try (KafkaConsumer<String, String> consommateur = new KafkaConsumer<>(config)) {
            consommateur.subscribe(List.of(topic));
            Instant limite = Instant.now().plusSeconds(secondes);
            while (Instant.now().isBefore(limite)) {
                for (ConsumerRecord<String, String> message : consommateur.poll(Duration.ofMillis(500))) {
                    if (cle.equals(message.key())) {
                        return Optional.of(message.value());
                    }
                }
            }
        }
        return Optional.empty();
    }
}
