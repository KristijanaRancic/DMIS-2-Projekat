package rs.projekat379.rest;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import rs.projekat379.dto.VoziloDto;
import rs.projekat379.model.Stranica;
import rs.projekat379.model.Vozilo;
import rs.projekat379.service.VoziloService;

@Path("/vozila")
@Produces(MediaType.APPLICATION_JSON)
public class VoziloResource {

    private final VoziloService servis = new VoziloService();

    @GET
    public Stranica<VoziloDto> lista(@QueryParam("status") String status,
                                     @QueryParam("kategorija") String kategorija,
                                     @QueryParam("page") @DefaultValue("0") int page,
                                     @QueryParam("size") @DefaultValue("10") int size) {
        Stranica<Vozilo> s = servis.lista(status, kategorija, page, size);
        List<VoziloDto> dto = s.getSadrzaj().stream().map(VoziloDto::iz).toList();
        return new Stranica<>(dto, s.getPage(), s.getSize(), s.getUkupnoElemenata());
    }

    @GET
    @Path("/{id}")
    public VoziloDto nadji(@PathParam("id") long id) {
        return VoziloDto.iz(servis.nadjiPoId(id));
    }
}