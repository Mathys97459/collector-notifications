package shop.collector.notifications.securite;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class RolesKeycloakTest {

    private static Jwt jeton(Map<String, Object> claims) {
        Jwt.Builder b = Jwt.withTokenValue("t").header("alg", "RS256")
            .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).subject("u-1");
        claims.forEach(b::claim);
        return b.build();
    }

    @Test
    void traduitLesRolesDuRoyaumeEnRolesSpring() {
        Jwt jwt = jeton(Map.of("realm_access", Map.of("roles", List.of("acheteur", "vendeur"))));

        assertThat(RolesKeycloak.extraire(jwt)).map(GrantedAuthority::getAuthority)
            .containsExactly("ROLE_acheteur", "ROLE_vendeur");
    }

    @Test
    void aucunRoleSansClaimRealmAccess() {
        assertThat(RolesKeycloak.extraire(jeton(Map.of("scope", "openid")))).isEmpty();
    }

    @Test
    void ignoreUnClaimRealmAccessMalForme() {
        assertThat(RolesKeycloak.extraire(jeton(Map.of("realm_access", Map.of("roles", "admin"))))).isEmpty();
    }

    @Test
    void lePrincipalEstLIdentifiantDuCompte() {
        Jwt jwt = jeton(Map.of("realm_access", Map.of("roles", List.of("admin"))));

        assertThat(SecuriteCollector.convertisseur().convert(jwt).getName()).isEqualTo("u-1");
    }
}
