package rs.projekat379.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import rs.projekat379.dto.VoziloDto;
import rs.projekat379.service.VoziloService;

@Path("/vozila")
@Produces(MediaType.APPLICATION_JSON)
public class VoziloResource {

    private final VoziloService servis = new VoziloService();

    @GET
    @Path("/{id}")
    public VoziloDto nadji(@PathParam("id") long id) {
        return VoziloDto.iz(servis.nadjiPoId(id));
    }
}