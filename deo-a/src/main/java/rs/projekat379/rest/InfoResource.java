package rs.projekat379.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;
import rs.projekat379.config.Pravila;

@Path("/info")
@Produces(MediaType.APPLICATION_JSON)
public class InfoResource {

    @GET
    public Map<String, Object> info() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("zastita", Pravila.ZASTITA.name());
        m.put("pauzaMs", Pravila.PAUZA_MS);
        return m;
    }
}