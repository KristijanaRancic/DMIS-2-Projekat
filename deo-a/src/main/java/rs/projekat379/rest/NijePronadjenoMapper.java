package rs.projekat379.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import rs.projekat379.dto.GreskaDto;
import rs.projekat379.exception.NijePronadjenoException;

@Provider
public class NijePronadjenoMapper implements ExceptionMapper<NijePronadjenoException> {

    @Override
    public Response toResponse(NijePronadjenoException e) {
        GreskaDto g = new GreskaDto(404, "NIJE_PRONADJENO", e.getMessage());
        return Response.status(404)
                .entity(g)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}