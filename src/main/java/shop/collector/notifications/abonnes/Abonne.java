package shop.collector.notifications.abonnes;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import shop.collector.notifications.evenements.PreferencesModifiees;

/** Copie locale des préférences d'un acheteur : le service n'appelle jamais comptes en direct. */
@Entity
@Table(name = "abonne")
public class Abonne {

    @Id
    @Column(name = "compte_id")
    private String compteId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "abonne_interet", joinColumns = @JoinColumn(name = "compte_id"))
    @Column(name = "categorie_id")
    private Set<UUID> centresInteret = new HashSet<>();

    @Column(name = "nouvel_article", nullable = false)
    private boolean nouvelArticle = true;

    @Column(name = "changement_prix", nullable = false)
    private boolean changementPrix = true;

    @Column(name = "par_email", nullable = false)
    private boolean parEmail;

    private String email;

    @Column(name = "modifie_le", nullable = false)
    private Instant modifieLe;

    protected Abonne() {
    }

    public Abonne(String compteId) {
        this.compteId = compteId;
        this.modifieLe = Instant.EPOCH;
    }

    /** Applique un événement, sauf s'il est plus ancien que l'état connu (rejeu ou désordre). */
    public void appliquer(PreferencesModifiees e) {
        Instant date = e.modifieLe() == null ? Instant.now() : e.modifieLe();
        if (date.isBefore(modifieLe)) {
            return;
        }
        centresInteret.clear();
        if (e.centresInteret() != null) {
            centresInteret.addAll(e.centresInteret());
        }
        nouvelArticle = e.nouvelArticle();
        changementPrix = e.changementPrix();
        parEmail = e.parEmail();
        email = e.parEmail() ? e.email() : null;
        modifieLe = date;
    }

    public String getCompteId() {
        return compteId;
    }

    public Set<UUID> getCentresInteret() {
        return Set.copyOf(centresInteret);
    }

    public boolean isNouvelArticle() {
        return nouvelArticle;
    }

    public boolean isChangementPrix() {
        return changementPrix;
    }

    public boolean veutDesEmails() {
        return parEmail && email != null;
    }

    public String getEmail() {
        return email;
    }
}
