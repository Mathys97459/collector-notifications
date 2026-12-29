package shop.collector.notifications;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import shop.collector.notifications.securite.RolesKeycloak;
import shop.collector.notifications.securite.SecuriteCollector;

/** Règles d'accès du service notifications. Toute route non listée ici est refusée. */
@Configuration
public class SecuriteConfig {

    @Bean
    SecurityFilterChain filtreSecurite(HttpSecurity http) throws Exception {
        return SecuriteCollector.construire(http, regles -> regles
            .requestMatchers("/api/notifications/**").hasRole(RolesKeycloak.ACHETEUR));
    }
}
