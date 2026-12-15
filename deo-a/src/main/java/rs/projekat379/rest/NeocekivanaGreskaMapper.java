package rs.projekat379.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import rs.projekat379.dto.GreskaDto;

@Provider
public class NeocekivanaGreskaMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable e) {
        e.printStackTrace();
        GreskaDto g = new GreskaDto(500, "GRESKA_SERVERA", "Neocekivana greska na serveru");
        return Response.status(500)
                .entity(g)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}