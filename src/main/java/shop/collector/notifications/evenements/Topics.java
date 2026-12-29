package shop.collector.notifications.evenements;

/**
 * Noms des topics Kafka du parcours v1. Ils sont créés explicitement
 * (création automatique désactivée sur les brokers).
 */
public final class Topics {

    /** Publié par articles quand un vendeur soumet un article. Lu par moderation. */
    public static final String ARTICLE_SOUMIS = "article.soumis";
    /** Publié par moderation quand un article passe le contrôle. Lu par articles, catalogue, notifications. */
    public static final String ARTICLE_PUBLIE = "article.publie";
    /** Publié par moderation quand un article est refusé. Lu par articles. */
    public static final String ARTICLE_REJETE = "article.rejete";
    /** Publié par articles à chaque changement de prix. Lu par catalogue, notifications et antifraude. */
    public static final String PRIX_MODIFIE = "article.prix-modifie";
    /** Publié par comptes quand un acheteur change ses centres d'intérêt ou ses préférences. Lu par notifications. */
    public static final String PREFERENCES_MODIFIEES = "compte.preferences-modifiees";

    private Topics() {
    }
}
