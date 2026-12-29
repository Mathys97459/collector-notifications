package shop.collector.notifications.boite;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Notifications de l'espace personnel de l'acheteur connecté. */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    public record NotificationVue(UUID id, TypeNotification type, UUID articleId, String message, boolean lue,
                                  boolean emailEnvoye, Instant creeeLe) {
        static NotificationVue de(Notification n) {
            return new NotificationVue(n.getId(), n.getType(), n.getArticleId(), n.getMessage(), n.isLue(),
                n.isEmailEnvoye(), n.getCreeeLe());
        }
    }

    private final NotificationRepository notifications;

    public NotificationController(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<NotificationVue> mesNotifications(JwtAuthenticationToken jeton) {
        return notifications.findTop50ByCompteIdOrderByCreeeLeDesc(jeton.getName()).stream()
            .map(NotificationVue::de).toList();
    }

    @PostMapping("/{id}/lue")
    @Transactional
    public ResponseEntity<Void> marquerLue(JwtAuthenticationToken jeton, @PathVariable UUID id) {
        Notification n = notifications.findById(id)
            .filter(x -> x.getCompteId().equals(jeton.getName()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        n.marquerLue();
        return ResponseEntity.noContent().build();
    }
}
