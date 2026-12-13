package rs.projekat379.model;

import java.util.List;

public class Stranica<T> {

    private final List<T> sadrzaj;
    private final int page;
    private final int size;
    private final long ukupnoElemenata;
    private final int ukupnoStranica;

    public Stranica(List<T> sadrzaj, int page, int size, long ukupnoElemenata) {
        this.sadrzaj = sadrzaj;
        this.page = page;
        this.size = size;
        this.ukupnoElemenata = ukupnoElemenata;
        this.ukupnoStranica = (int) ((ukupnoElemenata + size - 1) / size);
    }

    public List<T> getSadrzaj() { return sadrzaj; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getUkupnoElemenata() { return ukupnoElemenata; }
    public int getUkupnoStranica() { return ukupnoStranica; }
}