package rs.projekat379;

import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

public class Pokretac {
    public static void main(String[] args) throws Exception {
        ResourceConfig cfg = new ResourceConfig().packages("rs.projekat379.rest");
        URI adresa = URI.create("http://localhost:8080/api/");
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(adresa, cfg);
        System.out.println("Server radi: http://localhost:8080/api/vozila");
        System.out.println("Zastita: " + rs.projekat379.config.Pravila.ZASTITA);
        Thread.currentThread().join();
    }
}