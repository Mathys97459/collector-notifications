package shop.collector.notifications.boite;

import java.time.Instant;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import shop.collector.notifications.abonnes.AbonneRepository;
import shop.collector.notifications.evenements.ArticlePublie;
import shop.collector.notifications.evenements.PublieurEvenements;
import shop.collector.notifications.evenements.Topics;

/** US8 : prévient les acheteurs dont un centre d'intérêt correspond à la catégorie d'un article publié. */
@Component
public class NotificationNouvelArticle {

    private final AbonneRepository abonnes;
    private final Distributeur distributeur;
    private final PublieurEvenements evenements;

    public NotificationNouvelArticle(AbonneRepository abonnes, Distributeur distributeur, PublieurEvenements evenements) {
        this.abonnes = abonnes;
        this.distributeur = distributeur;
        this.evenements = evenements;
    }

    @KafkaListener(id = "notifications-nouvel-article", topics = Topics.ARTICLE_PUBLIE)
    @Transactional
    public void publie(String message) {
        ArticlePublie e = evenements.lire(message, ArticlePublie.class);
        Instant le = e.publieLe() == null ? Instant.now() : e.publieLe();
        String texte = "Nouvel article en " + e.categorie() + " : " + e.titre() + " à " + e.prix() + " €";
        abonnes.interessesParCategorie(e.categorieId()).stream()
            .filter(a -> !a.getCompteId().equals(e.vendeurId()))
            .forEach(a -> distributeur.distribuer(a, TypeNotification.NOUVEL_ARTICLE, e.articleId(), texte, le));
    }
}
