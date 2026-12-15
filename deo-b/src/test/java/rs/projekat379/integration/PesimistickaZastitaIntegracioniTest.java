package rs.projekat379.integration;

import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"zastita=PESIMISTICKA", "pauza.ms=20"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PesimistickaZastitaIntegracioniTest extends KonkurentnostTestBaza {
}
