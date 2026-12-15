package rs.projekat379.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import rs.projekat379.dto.KilometrazaZahtev;
import rs.projekat379.dto.RezervacijaDto;
import rs.projekat379.dto.RezervacijaZahtev;
import rs.projekat379.model.Rezervacija;
import rs.projekat379.model.Stranica;
import rs.projekat379.service.RezervacijaService;

@Path("/rezervacije")
@Produces(MediaType.APPLICATION_JSON)
public class RezervacijaResource {

    private final RezervacijaService servis = new RezervacijaService();

    @GET
    public Stranica<RezervacijaDto> lista(@QueryParam("korisnikId") Long korisnikId,
                                          @QueryParam("voziloId") Long voziloId,
                                          @QueryParam("status") String status,
                                          @QueryParam("page") @DefaultValue("0") int page,
                                          @QueryParam("size") @DefaultValue("10") int size) {
        Stranica<Rezervacija> s = servis.lista(korisnikId, voziloId, status, page, size);
        List<RezervacijaDto> dto = s.getSadrzaj().stream().map(RezervacijaDto::iz).toList();
        return new Stranica<>(dto, s.getPage(), s.getSize(), s.getUkupnoElemenata());
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response rezervisi(RezervacijaZahtev zahtev, @Context UriInfo uriInfo) {
        Rezervacija r = servis.rezervisi(zahtev);
        URI lokacija = uriInfo.getAbsolutePathBuilder().path(String.valueOf(r.getId())).build();
        return Response.created(lokacija).entity(RezervacijaDto.iz(r)).build();
    }

    @GET
    @Path("/{id}")
    public RezervacijaDto nadji(@PathParam("id") long id) {
        return RezervacijaDto.iz(servis.nadjiPoId(id));
    }

    @POST
    @Path("/{id}/otkazi")
    public RezervacijaDto otkazi(@PathParam("id") long id) {
        return RezervacijaDto.iz(servis.otkazi(id));
    }

    @POST
    @Path("/{id}/vrati")
    @Consumes(MediaType.APPLICATION_JSON)
    public RezervacijaDto vrati(@PathParam("id") long id, KilometrazaZahtev zahtev) {
        return RezervacijaDto.iz(servis.vrati(id, zahtev));
    }
}