package shop.collector.notifications;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

@TestDeService
class DemarrageTest {

    @Autowired
    MockMvc mvc;

    @Test
    void laSondeDeSanteEstPubliqueEtRepond() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    }

    @Test
    void uneRouteNonDeclareeEstRefuseeSansJeton() throws Exception {
        mvc.perform(get("/api/inconnue")).andExpect(status().isUnauthorized());
    }
}
