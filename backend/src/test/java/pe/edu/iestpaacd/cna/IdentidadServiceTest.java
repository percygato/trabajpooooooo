package pe.edu.iestpaacd.cna;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import pe.edu.iestpaacd.cna.dto.IdentidadDto;
import pe.edu.iestpaacd.cna.exception.ApiException;
import pe.edu.iestpaacd.cna.service.IdentidadService;

class IdentidadServiceTest {

    @Test
    void rechazaDniQueNoTieneOchoDigitos() {
        IdentidadService s = new IdentidadService(d -> new IdentidadDto(d, "A", "B"));
        assertThrows(ApiException.class, () -> s.consultar("1234567"));
        assertThrows(ApiException.class, () -> s.consultar("1234567a"));
    }

    @Test
    void noRepiteLaConsultaExternaParaElMismoDni() {
        AtomicInteger llamadas = new AtomicInteger();
        IdentidadService s = new IdentidadService(d -> {
            llamadas.incrementAndGet();
            return new IdentidadDto(d, "A", "B");
        });
        s.consultar("12345678");
        s.consultar("12345678");
        assertEquals(1, llamadas.get());
    }
}
