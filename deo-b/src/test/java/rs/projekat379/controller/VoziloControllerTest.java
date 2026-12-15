package rs.projekat379.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Vozilo;
import rs.projekat379.service.VoziloService;

@WebMvcTest(VoziloController.class)
class VoziloControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    VoziloService servis;

    @Test
    void listaVracaStranicenSadrzaj() throws Exception {
        Vozilo v = vozilo(1L, "KG-379-AB");
        given(servis.lista(eq("DOSTUPNO"), isNull(), eq(0), eq(10)))
                .willReturn(new PageImpl<>(List.of(v), PageRequest.of(0, 10), 1));

        mvc.perform(get("/vozila").param("status", "DOSTUPNO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sadrzaj[0].registracija").value("KG-379-AB"))
                .andExpect(jsonPath("$.ukupnoElemenata").value(1))
                .andExpect(jsonPath("$.page").value(0));
    }

    @Test
    void nepostojeceVoziloVraca404SaJedinstvenimFormatom() throws Exception {
        given(servis.nadjiPoId(99L)).willThrow(new NijePronadjenoException("Vozilo sa id 99 ne postoji"));

        mvc.perform(get("/vozila/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.greska").value("NIJE_PRONADJENO"))
                .andExpect(jsonPath("$.poruka").value("Vozilo sa id 99 ne postoji"));
    }

    @Test
    void neispravanZahtevVraca400() throws Exception {
        String telo = """
                {"registracija":"","marka":"Fiat","model":"Punto","kategorija":"MALI","godinaProizvodnje":1980}
                """;

        mvc.perform(post("/vozila").contentType(MediaType.APPLICATION_JSON).content(telo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.greska").value("NEVALIDAN_ZAHTEV"));
    }

    @Test
    void konfliktSeVracaKao409() throws Exception {
        given(servis.dodaj(any())).willThrow(new KonfliktException("Vozilo sa registracijom KG-379-AB vec postoji"));
        String telo = """
                {"registracija":"KG-379-AB","marka":"Renault","model":"Clio","kategorija":"MALI","godinaProizvodnje":2020}
                """;

        mvc.perform(post("/vozila").contentType(MediaType.APPLICATION_JSON).content(telo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.greska").value("KONFLIKT"));
    }

    private static Vozilo vozilo(Long id, String registracija) {
        Vozilo v = new Vozilo();
        v.setId(id);
        v.setRegistracija(registracija);
        v.setMarka("Renault");
        v.setModel("Clio");
        v.setKategorija("MALI");
        v.setGodinaProizvodnje(2020);
        v.setStatus("DOSTUPNO");
        return v;
    }
}
