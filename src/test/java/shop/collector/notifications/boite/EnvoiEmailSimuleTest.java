package shop.collector.notifications.boite;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EnvoiEmailSimuleTest {

    @Test
    void lAdresseEstMasqueeDansLesJournaux() {
        assertThat(EnvoiEmailSimule.masquer("bruno@collector.test")).isEqualTo("b***@collector.test");
        assertThat(EnvoiEmailSimule.masquer("x@y.z")).isEqualTo("***");
    }
}
