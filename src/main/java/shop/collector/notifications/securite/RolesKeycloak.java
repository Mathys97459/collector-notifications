package shop.collector.notifications.securite;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Traduit les rôles du royaume Keycloak (claim realm_access.roles) en rôles Spring.
 * Exemple : le rôle « vendeur » devient l'autorité ROLE_vendeur.
 */
public final class RolesKeycloak {

    public static final String ACHETEUR = "acheteur";
    public static final String VENDEUR = "vendeur";
    public static final String ADMIN = "admin";

    private RolesKeycloak() {
    }

    public static Collection<GrantedAuthority> extraire(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream()
            .filter(String.class::isInstance)
            .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
            .toList();
    }
}
