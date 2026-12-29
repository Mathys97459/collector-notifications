package shop.collector.notifications.securite;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Socle de sécurité commun à tous les services :
 * API sans état, jeton Keycloak obligatoire sauf sur les sondes et les routes déclarées publiques,
 * rôles lus dans le jeton, refus par défaut de toute route non déclarée.
 */
public final class SecuriteCollector {

    private SecuriteCollector() {
    }

    public static SecurityFilterChain construire(
            HttpSecurity http,
            Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> regles)
            throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(h -> h.contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'")))
            .authorizeHttpRequests(a -> {
                a.requestMatchers(HttpMethod.GET, "/actuator/health/**", "/actuator/info", "/actuator/prometheus").permitAll();
                a.requestMatchers("/error").permitAll();
                regles.customize(a);
                a.anyRequest().denyAll();
            })
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(convertisseur())));
        return http.build();
    }

    public static JwtAuthenticationConverter convertisseur() {
        JwtAuthenticationConverter convertisseur = new JwtAuthenticationConverter();
        convertisseur.setJwtGrantedAuthoritiesConverter(RolesKeycloak::extraire);
        // Identifiant stable du compte Keycloak (claim sub), jamais l'email.
        convertisseur.setPrincipalClaimName("sub");
        return convertisseur;
    }
}
