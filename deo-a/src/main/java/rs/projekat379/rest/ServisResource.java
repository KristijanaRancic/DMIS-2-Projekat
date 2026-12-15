package rs.projekat379.rest;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import rs.projekat379.service.ServisService;

@Path("/servisi")
@Produces(MediaType.APPLICATION_JSON)
public class ServisResource {

    private final ServisService servis = new ServisService();

    @POST
    @Path("/vozilo/{voziloId}/zavrsi")
    public Response zavrsi(@PathParam("voziloId") long voziloId) {
        servis.zavrsi(voziloId);
        return Response.noContent().build();
    }
}