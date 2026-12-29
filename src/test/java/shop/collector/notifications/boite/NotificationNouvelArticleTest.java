package shop.collector.notifications.boite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static shop.collector.notifications.Jetons.acheteur;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import shop.collector.notifications.EnvoiKafka;
import shop.collector.notifications.TestDeService;
import shop.collector.notifications.abonnes.AbonneRepository;
import shop.collector.notifications.evenements.Topics;

/**
 * Critères d'acceptation de l'US8 (Mathys97459/collector-app#15)
 * et « une notification désactivée n'est plus envoyée » de l'US7 (#14).
 */
@TestDeService
class NotificationNouvelArticleTest {

    @Autowired
    EmbeddedKafkaBroker broker;

    @Autowired
    MockMvc mvc;

    @Autowired
    NotificationRepository notifications;

    @Autowired
    AbonneRepository abonnes;

    @MockitoSpyBean
    EnvoiEmail email;

    private void preferences(String compte, UUID categorie, boolean nouvelArticle, boolean parEmail) throws Exception {
        EnvoiKafka.envoyer(broker, Topics.PREFERENCES_MODIFIEES, compte, """
            {"compteId":"%s","centresInteret":["%s"],"nouvelArticle":%s,"changementPrix":true,"parEmail":%s,
             "email":%s,"modifieLe":"%s"}""".formatted(compte, categorie, nouvelArticle, parEmail,
            parEmail ? "\"" + compte + "@collector.test\"" : "null", Instant.now()));
        await().atMost(Duration.ofSeconds(15)).until(() -> abonnes.findById(compte)
            .map(a -> a.isNouvelArticle() == nouvelArticle).orElse(false));
    }

    private UUID publier(UUID categorie, String vendeur) throws Exception {
        UUID article = UUID.randomUUID();
        EnvoiKafka.envoyer(broker, Topics.ARTICLE_PUBLIE, article.toString(), """
            {"articleId":"%s","vendeurId":"%s","categorieId":"%s","categorie":"Vinyles","titre":"Vinyle rare",
             "prix":80.0,"publieLe":"%s"}""".formatted(article, vendeur, categorie, Instant.now()));
        return article;
    }

    @Test
    void laNotificationApparaitDansLEspaceMoinsDe5SecondesApresLaPublication() throws Exception {
        UUID vinyles = UUID.randomUUID();
        preferences("n-1", vinyles, true, true);

        UUID article = publier(vinyles, "v-1");

        await().atMost(Duration.ofSeconds(5)).until(() -> !notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-1").isEmpty());
        mvc.perform(get("/api/notifications").with(acheteur("n-1")))
            .andExpect(jsonPath("$[0].type").value("NOUVEL_ARTICLE"))
            .andExpect(jsonPath("$[0].articleId").value(article.toString()))
            .andExpect(jsonPath("$[0].emailEnvoye").value(true));
        verify(email).envoyer(eq("n-1@collector.test"), anyString(), anyString());
    }

    @Test
    void aucuneNotificationSiCeTypeEstDesactive() throws Exception {
        UUID timbres = UUID.randomUUID();
        preferences("n-2", timbres, true, false);
        preferences("n-2", timbres, false, false);

        publier(timbres, "v-1");
        // Témoin : un autre acheteur intéressé reçoit bien la notification.
        preferences("n-3", timbres, true, false);
        publier(timbres, "v-1");
        await().atMost(Duration.ofSeconds(10)).until(() -> !notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-3").isEmpty());

        assertThat(notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-2")).isEmpty();
    }

    @Test
    void sansEmailAccepteRienNEstEnvoyeParEmail() throws Exception {
        UUID bd = UUID.randomUUID();
        preferences("n-4", bd, true, false);

        publier(bd, "v-1");

        await().atMost(Duration.ofSeconds(10)).until(() -> !notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-4").isEmpty());
        verify(email, never()).envoyer(eq("n-4@collector.test"), anyString(), anyString());
    }

    @Test
    void leVendeurNEstPasNotifieDeSonPropreArticle() throws Exception {
        UUID jouets = UUID.randomUUID();
        preferences("n-5", jouets, true, false);
        preferences("n-6", jouets, true, false);

        publier(jouets, "n-5");

        await().atMost(Duration.ofSeconds(10)).until(() -> !notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-6").isEmpty());
        assertThat(notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-5")).isEmpty();
    }

    @Test
    void unAcheteurNeLitQueSesNotificationsEtLesMarqueLues() throws Exception {
        UUID affiches = UUID.randomUUID();
        preferences("n-7", affiches, true, false);
        publier(affiches, "v-1");
        await().atMost(Duration.ofSeconds(10)).until(() -> !notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-7").isEmpty());
        UUID id = notifications.findTop50ByCompteIdOrderByCreeeLeDesc("n-7").getFirst().getId();

        mvc.perform(post("/api/notifications/" + id + "/lue").with(acheteur("autre"))).andExpect(status().isNotFound());
        mvc.perform(post("/api/notifications/" + id + "/lue").with(acheteur("n-7"))).andExpect(status().isNoContent());
        assertThat(notifications.findById(id).orElseThrow().isLue()).isTrue();
        mvc.perform(get("/api/notifications")).andExpect(status().isUnauthorized());
    }
}
