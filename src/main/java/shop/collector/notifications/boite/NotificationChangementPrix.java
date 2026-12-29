package shop.collector.notifications.boite;

import java.time.Instant;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import shop.collector.notifications.abonnes.Abonne;
import shop.collector.notifications.abonnes.AbonneRepository;
import shop.collector.notifications.evenements.PrixModifie;
import shop.collector.notifications.evenements.PublieurEvenements;
import shop.collector.notifications.evenements.Topics;
import shop.collector.notifications.suivis.SuiviRepository;

/**
 * US10 : prévient les acheteurs qui suivent l'article. Ce consommateur lit le même topic que l'antifraude,
 * dans son propre groupe : les deux reçoivent chaque changement, indépendamment.
 */
@Component
public class NotificationChangementPrix {

    private final SuiviRepository suivis;
    private final AbonneRepository abonnes;
    private final Distributeur distributeur;
    private final PublieurEvenements evenements;

    public NotificationChangementPrix(SuiviRepository suivis, AbonneRepository abonnes, Distributeur distributeur,
                                      PublieurEvenements evenements) {
        this.suivis = suivis;
        this.abonnes = abonnes;
        this.distributeur = distributeur;
        this.evenements = evenements;
    }

    @KafkaListener(id = "notifications-prix", topics = Topics.PRIX_MODIFIE)
    @Transactional
    public void prixModifie(String message) {
        PrixModifie e = evenements.lire(message, PrixModifie.class);
        Instant le = e.modifieLe() == null ? Instant.now() : e.modifieLe();
        String texte = "Le prix de « " + e.titre() + " » passe de " + e.ancienPrix() + " € à " + e.nouveauPrix() + " €";
        suivis.findByCleArticleId(e.articleId()).forEach(suivi -> {
            // Sans préférences connues, les valeurs par défaut s'appliquent : notification active, pas d'email.
            Abonne abonne = abonnes.findById(suivi.getCompteId()).orElseGet(() -> new Abonne(suivi.getCompteId()));
            if (abonne.isChangementPrix()) {
                distributeur.distribuer(abonne, TypeNotification.CHANGEMENT_PRIX, e.articleId(), texte, le);
            }
        });
    }
}
