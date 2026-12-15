package rs.projekat379.config;

public final class Pravila {

    // Poslednja cifra indeksa 379
    public static final int C = 9;

    public static final int KAPACITET_VOZILA = 10 + C;
    public static final int PRAG_SERVISA_KM = 5000 + C * 1000;
    public static final int NAJDUZI_TERMIN_DANA = 3 + (C % 4);
    public static final int MAX_AKTIVNIH_REZERVACIJA = 2;
    
    public static final Zastita ZASTITA =
            Zastita.valueOf(System.getProperty("zastita", "PESIMISTICKA").toUpperCase());

    public static final int PAUZA_MS = Integer.getInteger("pauza.ms", 0);

    private Pravila() {
    }
}