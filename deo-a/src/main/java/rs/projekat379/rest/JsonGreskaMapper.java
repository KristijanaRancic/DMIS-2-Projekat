package rs.projekat379.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import rs.projekat379.dto.GreskaDto;

@Provider
public class JsonGreskaMapper implements ExceptionMapper<JsonProcessingException> {

    @Override
    public Response toResponse(JsonProcessingException e) {
        GreskaDto g = new GreskaDto(400, "NEVALIDAN_ZAHTEV",
                "Neispravan JSON ili format polja u telu zahteva");
        return Response.status(400)
                .entity(g)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}