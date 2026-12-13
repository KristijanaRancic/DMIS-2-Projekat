package rs.projekat379;

import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import rs.projekat379.rest.NijePronadjenoMapper;
import rs.projekat379.rest.VoziloResource;

public class Pokretac {
    public static void main(String[] args) throws Exception {
        ResourceConfig cfg = new ResourceConfig(VoziloResource.class, NijePronadjenoMapper.class);
        URI adresa = URI.create("http://localhost:8080/api/");
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(adresa, cfg);
        System.out.println("Server radi: http://localhost:8080/api/vozila/1");
        Thread.currentThread().join();
    }
}