package rs.projekat379.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import rs.projekat379.dto.RezervacijaDto;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.service.RezervacijaService;

@WebMvcTest(RezervacijaController.class)
class RezervacijaControllerTest {

    private static final String TELO = """
            {"voziloId":1,"korisnikId":4,"terminOd":"2027-08-01T08:00:00","terminDo":"2027-08-03T08:00:00"}
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    RezervacijaService servis;

    @Test
    void uspesnaRezervacijaVraca201SaLokacijom() throws Exception {
        given(servis.rezervisi(any())).willReturn(new RezervacijaDto(7L, 1L, 4L,
                LocalDateTime.of(2027, 8, 1, 8, 0), LocalDateTime.of(2027, 8, 3, 8, 0), "AKTIVNA", null));

        mvc.perform(post("/rezervacije").contentType(MediaType.APPLICATION_JSON).content(TELO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/rezervacije/7")))
                .andExpect(jsonPath("$.status").value("AKTIVNA"));
    }

    @Test
    void preklapanjeTerminaVraca409() throws Exception {
        given(servis.rezervisi(any())).willThrow(new KonfliktException("Vozilo je vec rezervisano u trazenom terminu"));

        mvc.perform(post("/rezervacije").contentType(MediaType.APPLICATION_JSON).content(TELO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.poruka").value("Vozilo je vec rezervisano u trazenom terminu"));
    }

    @Test
    void zahtevBezTerminaVraca400() throws Exception {
        mvc.perform(post("/rezervacije").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"voziloId\":1,\"korisnikId\":4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.greska").value("NEVALIDAN_ZAHTEV"));
    }
}
