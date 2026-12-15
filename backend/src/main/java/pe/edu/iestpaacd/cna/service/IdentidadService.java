package pe.edu.iestpaacd.cna.service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import pe.edu.iestpaacd.cna.client.IdentidadClient;
import pe.edu.iestpaacd.cna.dto.IdentidadDto;
import pe.edu.iestpaacd.cna.exception.ApiException;

@Service
public class IdentidadService {

    private record Entrada(IdentidadDto dato, Instant expira) {}

    private final IdentidadClient client;
    /** Cache en memoria para no gastar la cuota gratuita dos veces por el mismo DNI. */
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    public IdentidadService(IdentidadClient client) {
        this.client = client;
    }

    public IdentidadDto consultar(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El DNI debe tener exactamente 8 dígitos.");
        }
        Entrada e = cache.get(dni);
        if (e != null && e.expira().isAfter(Instant.now())) {
            return e.dato();
        }
        IdentidadDto dato = client.consultar(dni);
        if (cache.size() > 2000) cache.clear();
        cache.put(dni, new Entrada(dato, Instant.now().plusSeconds(3600)));
        return dato;
    }
}
