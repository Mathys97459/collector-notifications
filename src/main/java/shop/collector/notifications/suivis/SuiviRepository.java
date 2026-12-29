package shop.collector.notifications.suivis;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SuiviRepository extends JpaRepository<Suivi, Suivi.Cle> {

    List<Suivi> findByCleArticleId(UUID articleId);

    List<Suivi> findByCleCompteIdOrderBySuiviDepuisDesc(String compteId);
}
