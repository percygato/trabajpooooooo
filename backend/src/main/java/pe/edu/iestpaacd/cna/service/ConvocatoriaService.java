package pe.edu.iestpaacd.cna.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import pe.edu.iestpaacd.cna.exception.ApiException;
import pe.edu.iestpaacd.cna.model.Convocatoria;
import pe.edu.iestpaacd.cna.repository.ConvocatoriaRepository;

@Service
public class ConvocatoriaService {

    private final ConvocatoriaRepository repo;

    public ConvocatoriaService(ConvocatoriaRepository repo) {
        this.repo = repo;
    }

    public Convocatoria vigente() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        return repo.findByEstadoTrue().stream()
                .filter(c -> !hoy.isBefore(c.getFechaInicio()) && !hoy.isAfter(c.getFechaFin()))
                .max(Comparator.comparing(Convocatoria::getFechaInicio))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No hay una convocatoria de inscripción abierta."));
    }

    public List<Convocatoria> listar() {
        return repo.findAll();
    }

    public Convocatoria guardar(String id, Convocatoria datos) {
        if (datos.getNombre() == null || datos.getNombre().isBlank() || datos.getFechaInicio() == null
                || datos.getFechaFin() == null || datos.getFechaFin().isBefore(datos.getFechaInicio())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Revisa el nombre y las fechas de la convocatoria.");
        }
        if (id != null && !repo.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada.");
        }
        datos.setId(id);
        return repo.save(datos);
    }
}
