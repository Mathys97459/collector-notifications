package shop.collector.notifications.boite;

/** Envoi d'un email de notification. Simulé dans le POC ; Exchange Online (SMTP) en cible. */
public interface EnvoiEmail {

    void envoyer(String destinataire, String sujet, String texte);
}
