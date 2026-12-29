package shop.collector.notifications;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import java.util.List;
import java.util.Map;

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

import shop.collector.notifications.securite.RolesKeycloak;

/** Jetons Keycloak simulés pour les tests d'API, rôles lus par le vrai convertisseur. */
public final class Jetons {

    private Jetons() {
    }

    public static JwtRequestPostProcessor compte(String id, String... roles) {
        return jwt()
            .jwt(j -> j.subject(id).claim("realm_access", Map.of("roles", List.of(roles))))
            .authorities(RolesKeycloak::extraire);
    }

    public static JwtRequestPostProcessor admin() {
        return compte("admin-1", "acheteur", "admin");
    }

    public static JwtRequestPostProcessor vendeur(String id) {
        return compte(id, "acheteur", "vendeur");
    }

    public static JwtRequestPostProcessor acheteur(String id) {
        return compte(id, "acheteur");
    }
}
