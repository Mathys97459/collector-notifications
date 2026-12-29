package shop.collector.notifications.suivis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static shop.collector.notifications.Jetons.acheteur;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.web.servlet.MockMvc;

import shop.collector.notifications.EnvoiKafka;
import shop.collector.notifications.TestDeService;
import shop.collector.notifications.abonnes.AbonneRepository;
import shop.collector.notifications.boite.NotificationRepository;
import shop.collector.notifications.evenements.Topics;

/** Critères d'acceptation de l'US10 (Mathys97459/collector-app#17). */
@TestDeService
class NotificationChangementPrixTest {

    @Autowired
    EmbeddedKafkaBroker broker;

    @Autowired
    MockMvc mvc;

    @Autowired
    NotificationRepository notifications;

    @Autowired
    AbonneRepository abonnes;

    private void changementDePrix(UUID article, String ancien, String nouveau) throws Exception {
        EnvoiKafka.envoyer(broker, Topics.PRIX_MODIFIE, article.toString(), """
            {"articleId":"%s","vendeurId":"v-1","titre":"Montre Lip","ancienPrix":%s,"nouveauPrix":%s,"modifieLe":"%s"}"""
            .formatted(article, ancien, nouveau, Instant.now()));
    }

    private boolean aUneNotification(String compte) {
        return !notifications.findTop50ByCompteIdOrderByCreeeLeDesc(compte).isEmpty();
    }

    @Test
    void lAcheteurQuiSuitLArticleEstNotifieEnMoinsDe5Secondes() throws Exception {
        UUID article = UUID.randomUUID();
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-1"))).andExpect(status().isNoContent());

        changementDePrix(article, "300.00", "250.00");

        await().atMost(Duration.ofSeconds(5)).until(() -> aUneNotification("s-1"));
        mvc.perform(get("/api/notifications").with(acheteur("s-1")))
            .andExpect(jsonPath("$[0].type").value("CHANGEMENT_PRIX"))
            .andExpect(jsonPath("$[0].message").value("Le prix de « Montre Lip » passe de 300.00 € à 250.00 €"));
    }

    @Test
    void lesAcheteursNonInteressesNeRecoiventRien() throws Exception {
        UUID suivi = UUID.randomUUID();
        UUID autre = UUID.randomUUID();
        mvc.perform(put("/api/notifications/suivis/" + suivi).with(acheteur("s-2")));
        mvc.perform(put("/api/notifications/suivis/" + autre).with(acheteur("s-3")));

        changementDePrix(suivi, "10", "9");

        await().atMost(Duration.ofSeconds(10)).until(() -> aUneNotification("s-2"));
        assertThat(aUneNotification("s-3")).isFalse();
    }

    @Test
    void unAcheteurQuiNeSuitPlusLArticleNEstPlusNotifie() throws Exception {
        UUID article = UUID.randomUUID();
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-4")));
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-5")));
        mvc.perform(delete("/api/notifications/suivis/" + article).with(acheteur("s-4"))).andExpect(status().isNoContent());

        changementDePrix(article, "10", "9");

        await().atMost(Duration.ofSeconds(10)).until(() -> aUneNotification("s-5"));
        assertThat(aUneNotification("s-4")).isFalse();
    }

    @Test
    void laNotificationDeChangementDePrixPeutEtreDesactivee() throws Exception {
        UUID article = UUID.randomUUID();
        EnvoiKafka.envoyer(broker, Topics.PREFERENCES_MODIFIEES, "s-6", """
            {"compteId":"s-6","centresInteret":[],"nouvelArticle":true,"changementPrix":false,"parEmail":false,
             "modifieLe":"%s"}""".formatted(Instant.now()));
        await().atMost(Duration.ofSeconds(10)).until(() -> abonnes.existsById("s-6"));
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-6")));
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-7")));

        changementDePrix(article, "10", "9");

        await().atMost(Duration.ofSeconds(10)).until(() -> aUneNotification("s-7"));
        assertThat(aUneNotification("s-6")).isFalse();
    }

    @Test
    void suivreDeuxFoisLeMemeArticleNeCreeQuUnSuivi() throws Exception {
        UUID article = UUID.randomUUID();
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-8")));
        mvc.perform(put("/api/notifications/suivis/" + article).with(acheteur("s-8")));

        mvc.perform(get("/api/notifications/suivis").with(acheteur("s-8"))).andExpect(jsonPath("$.length()").value(1));
    }
}
