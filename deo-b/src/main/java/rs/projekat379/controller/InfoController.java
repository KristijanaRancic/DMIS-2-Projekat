package rs.projekat379.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/info")
public class InfoController {

    private final String zastita;
    private final int pauzaMs;

    public InfoController(@Value("${zastita:PESIMISTICKA}") String zastita,
                          @Value("${pauza.ms:0}") int pauzaMs) {
        this.zastita = zastita;
        this.pauzaMs = pauzaMs;
    }

    @GetMapping
    public Map<String, Object> info() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("zastita", zastita);
        m.put("pauzaMs", pauzaMs);
        return m;
    }
}