package rs.projekat379.klijent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rs.projekat379.config.Baza;

public class KlijentOpterecenja {

    private static final int BROJ_ZAHTEVA = 50;
    private static final long VOZILO_ID = 2;
    private static final String TERMIN_OD = "2027-08-01T08:00:00";
    private static final String TERMIN_DO = "2027-08-03T08:00:00";
    private static final String PREFIKS = "test379.k";

    public static void main(String[] args) throws Exception {
        String deo = args.length > 0 ? args[0] : "A";
        String osnova = args.length > 1 ? args[1] : "http://localhost:8080/api";
        HttpClient klijent = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

        String zastita;
        String pauza;
        try {
            String info = get(klijent, osnova + "/info");
            zastita = izvuci(info, "\"zastita\"\\s*:\\s*\"(\\w+)\"");
            pauza = izvuci(info, "\"pauzaMs\"\\s*:\\s*(\\d+)");
        } catch (Exception e) {
            System.out.println("Server nije dostupan na " + osnova + " (" + e.getMessage() + ")");
            return;
        }

        List<Long> korisnici = pripremi();
        if (korisnici.size() < BROJ_ZAHTEVA) {
            System.out.println("Nema dovoljno test korisnika u bazi");
            System.exit(1);
        }

        ExecutorService izvrsilac = Executors.newFixedThreadPool(BROJ_ZAHTEVA);
        CountDownLatch spremni = new CountDownLatch(BROJ_ZAHTEVA);
        CountDownLatch start = new CountDownLatch(1);
        List<String> linije = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger uspesno = new AtomicInteger();
        AtomicInteger odbijeno = new AtomicInteger();
        AtomicInteger ostalo = new AtomicInteger();

        for (int i = 0; i < BROJ_ZAHTEVA; i++) {
            final int redni = i + 1;
            final long korisnikId = korisnici.get(i);
            izvrsilac.submit(() -> {
                String telo = "{\"voziloId\":" + VOZILO_ID + ",\"korisnikId\":" + korisnikId
                        + ",\"terminOd\":\"" + TERMIN_OD + "\",\"terminDo\":\"" + TERMIN_DO + "\"}";
                HttpRequest zahtev = HttpRequest.newBuilder()
                        .uri(URI.create(osnova + "/rezervacije"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(telo))
                        .build();
                spremni.countDown();
                try {
                    start.await();
                    HttpResponse<String> odgovor = klijent.send(zahtev, HttpResponse.BodyHandlers.ofString());
                    int status = odgovor.statusCode();
                    if (status == 201) {
                        uspesno.incrementAndGet();
                    } else if (status == 409) {
                        odbijeno.incrementAndGet();
                    } else {
                        ostalo.incrementAndGet();
                    }
                    linije.add(String.format("zahtev %02d korisnik %d -> %d %s",
                            redni, korisnikId, status, skrati(odgovor.body())));
                } catch (Exception e) {
                    ostalo.incrementAndGet();
                    linije.add(String.format("zahtev %02d korisnik %d -> GRESKA %s",
                            redni, korisnikId, e));
                }
            });
        }

        spremni.await();
        long pocetak = System.nanoTime();
        start.countDown();
        izvrsilac.shutdown();
        izvrsilac.awaitTermination(2, TimeUnit.MINUTES);
        long trajanjeMs = (System.nanoTime() - pocetak) / 1_000_000;

        long[] stanje = stanje();
        long aktivnih = stanje[0];
        long parova = stanje[1];
        String zakljucak = (aktivnih <= 1 && parova == 0)
                ? "ISPRAVNO: nema dvostruke rezervacije"
                : "GRESKA: dvostruka rezervacija (" + aktivnih + " aktivnih rezervacija za isto vozilo i termin)";

        Collections.sort(linije);
        List<String> log = new ArrayList<>();
        log.add("Test konkurentnosti - indeks 379 - Deo " + deo);
        log.add("Datum: " + LocalDateTime.now());
        log.add("Zastita: " + zastita);
        log.add("Pauza izmedju provere i upisa (ms): " + pauza);
        log.add("Broj istovremenih zahteva: " + BROJ_ZAHTEVA);
        log.add("Vozilo: " + VOZILO_ID + ", termin: " + TERMIN_OD + " - " + TERMIN_DO);
        log.add("Korisnici: " + PREFIKS + "01 .. " + PREFIKS + BROJ_ZAHTEVA);
        log.add("");
        log.addAll(linije);
        log.add("");
        log.add("Uspesnih (201): " + uspesno.get());
        log.add("Odbijenih (409): " + odbijeno.get());
        log.add("Ostalo: " + ostalo.get());
        log.add("Trajanje (ms): " + trajanjeMs);
        log.add("Stanje u bazi: aktivnih rezervacija za vozilo " + VOZILO_ID + " = " + aktivnih
                + ", parova koji se preklapaju = " + parova);
        log.add("Zakljucak: " + zakljucak);

        String tekst = String.join(System.lineSeparator(), log);
        System.out.println(tekst);

        Path fajl = Path.of("logovi", "test-konkurentnosti-deo-" + deo + "-" + zastita + "-379.log");
        Files.createDirectories(fajl.getParent());
        Files.writeString(fajl, tekst);
        System.out.println();
        System.out.println("Log sacuvan: " + fajl.toAbsolutePath());
        System.exit(0);
    }

    private static String get(HttpClient klijent, String url) throws Exception {
        HttpRequest zahtev = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        return klijent.send(zahtev, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String izvuci(String tekst, String regex) {
        Matcher m = Pattern.compile(regex).matcher(tekst);
        return m.find() ? m.group(1) : "NEPOZNATO";
    }

    private static String skrati(String tekst) {
        String jedanRed = tekst == null ? "" : tekst.replace("\r", " ").replace("\n", " ");
        return jedanRed.length() > 140 ? jedanRed.substring(0, 140) + "..." : jedanRed;
    }

    private static List<Long> pripremi() throws SQLException {
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT IGNORE INTO korisnik (korisnicko_ime, ime_prezime) VALUES (?, ?)")) {
                    for (int i = 1; i <= BROJ_ZAHTEVA; i++) {
                        ps.setString(1, String.format("%s%02d", PREFIKS, i));
                        ps.setString(2, String.format("Test Korisnik %02d 379", i));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM rezervacija WHERE vozilo_id = ? "
                        + "OR korisnik_id IN (SELECT id FROM korisnik WHERE korisnicko_ime LIKE ?)")) {
                    ps.setLong(1, VOZILO_ID);
                    ps.setString(2, PREFIKS + "%");
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE vozilo SET version = 0, status = 'DOSTUPNO' WHERE id = ?")) {
                    ps.setLong(1, VOZILO_ID);
                    ps.executeUpdate();
                }
                List<Long> ids = new ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT id FROM korisnik WHERE korisnicko_ime LIKE ? ORDER BY id")) {
                    ps.setString(1, PREFIKS + "%");
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            ids.add(rs.getLong(1));
                        }
                    }
                }
                c.commit();
                return ids;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static long[] stanje() throws SQLException {
        try (Connection c = Baza.izvor().getConnection()) {
            long aktivnih;
            long parova;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM rezervacija WHERE vozilo_id = ? AND status = 'AKTIVNA'")) {
                ps.setLong(1, VOZILO_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    aktivnih = rs.getLong(1);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM rezervacija a JOIN rezervacija b "
                    + "ON a.vozilo_id = b.vozilo_id AND a.id < b.id "
                    + "AND a.status = 'AKTIVNA' AND b.status = 'AKTIVNA' "
                    + "AND a.termin_od < b.termin_do AND a.termin_do > b.termin_od "
                    + "WHERE a.vozilo_id = ?")) {
                ps.setLong(1, VOZILO_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    parova = rs.getLong(1);
                }
            }
            return new long[] {aktivnih, parova};
        }
    }
}