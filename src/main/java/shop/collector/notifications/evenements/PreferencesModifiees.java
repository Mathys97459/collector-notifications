package shop.collector.notifications.evenements;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Événement lu sur compte.preferences-modifiees (publié par comptes). */
public record PreferencesModifiees(String compteId, Set<UUID> centresInteret, boolean nouvelArticle,
                                   boolean changementPrix, boolean parEmail, String email, Instant modifieLe) {
}
