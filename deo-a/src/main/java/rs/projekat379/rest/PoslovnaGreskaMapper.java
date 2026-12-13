package rs.projekat379.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import rs.projekat379.dto.GreskaDto;
import rs.projekat379.exception.PoslovnaGreska;

@Provider
public class PoslovnaGreskaMapper implements ExceptionMapper<PoslovnaGreska> {

    @Override
    public Response toResponse(PoslovnaGreska e) {
        GreskaDto g = new GreskaDto(e.getStatus(), e.getOznaka(), e.getMessage());
        return Response.status(e.getStatus())
                .entity(g)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}