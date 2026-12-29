package shop.collector.notifications.boite;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findTop50ByCompteIdOrderByCreeeLeDesc(String compteId);

    boolean existsByCompteIdAndTypeAndArticleIdAndCreeeLe(String compteId, TypeNotification type, UUID articleId,
                                                         Instant creeeLe);
}
