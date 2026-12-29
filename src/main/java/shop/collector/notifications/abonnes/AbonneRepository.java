package shop.collector.notifications.abonnes;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AbonneRepository extends JpaRepository<Abonne, String> {

    @Query("select a from Abonne a join a.centresInteret c where c = :categorieId and a.nouvelArticle = true")
    List<Abonne> interessesParCategorie(UUID categorieId);
}
