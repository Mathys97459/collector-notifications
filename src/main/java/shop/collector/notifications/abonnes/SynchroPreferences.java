package shop.collector.notifications.abonnes;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import shop.collector.notifications.evenements.PreferencesModifiees;
import shop.collector.notifications.evenements.PublieurEvenements;
import shop.collector.notifications.evenements.Topics;

@Component
public class SynchroPreferences {

    private final AbonneRepository abonnes;
    private final PublieurEvenements evenements;

    public SynchroPreferences(AbonneRepository abonnes, PublieurEvenements evenements) {
        this.abonnes = abonnes;
        this.evenements = evenements;
    }

    @KafkaListener(topics = Topics.PREFERENCES_MODIFIEES)
    @Transactional
    public void appliquer(String message) {
        PreferencesModifiees e = evenements.lire(message, PreferencesModifiees.class);
        Abonne abonne = abonnes.findById(e.compteId()).orElseGet(() -> abonnes.save(new Abonne(e.compteId())));
        abonne.appliquer(e);
    }
}
