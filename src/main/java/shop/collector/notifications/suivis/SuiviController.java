package shop.collector.notifications.suivis;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** US10 : l'acheteur suit ou ne suit plus un article. */
@RestController
@RequestMapping("/api/notifications/suivis")
public class SuiviController {

    public record SuiviVue(UUID articleId, Instant suiviDepuis) {
    }

    private final SuiviRepository suivis;

    public SuiviController(SuiviRepository suivis) {
        this.suivis = suivis;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<SuiviVue> mesSuivis(JwtAuthenticationToken jeton) {
        return suivis.findByCleCompteIdOrderBySuiviDepuisDesc(jeton.getName()).stream()
            .map(s -> new SuiviVue(s.getArticleId(), s.getSuiviDepuis())).toList();
    }

    @PutMapping("/{articleId}")
    @Transactional
    public ResponseEntity<Void> suivre(JwtAuthenticationToken jeton, @PathVariable UUID articleId) {
        Suivi.Cle cle = new Suivi.Cle(jeton.getName(), articleId);
        if (!suivis.existsById(cle)) {
            suivis.save(new Suivi(jeton.getName(), articleId));
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{articleId}")
    @Transactional
    public ResponseEntity<Void> neplusSuivre(JwtAuthenticationToken jeton, @PathVariable UUID articleId) {
        suivis.deleteById(new Suivi.Cle(jeton.getName(), articleId));
        return ResponseEntity.noContent().build();
    }
}
