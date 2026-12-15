package pe.edu.iestpaacd.cna.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import pe.edu.iestpaacd.cna.exception.ApiException;
import pe.edu.iestpaacd.cna.model.ProgramaEstudio;
import pe.edu.iestpaacd.cna.repository.ProgramaRepository;

@Service
public class ProgramaService {

    private final ProgramaRepository repo;

    public ProgramaService(ProgramaRepository repo) {
        this.repo = repo;
    }

    public List<ProgramaEstudio> activos() {
        return repo.findByEstadoTrueOrderByNombre();
    }

    public List<ProgramaEstudio> todos() {
        return repo.findAll();
    }

    public ProgramaEstudio activo(String id) {
        return repo.findById(id).filter(ProgramaEstudio::isEstado)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El programa seleccionado no está disponible."));
    }

    public ProgramaEstudio guardar(String id, ProgramaEstudio datos) {
        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre del programa es obligatorio.");
        }
        if (id != null && !repo.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Programa no encontrado.");
        }
        datos.setId(id);
        datos.setNombre(datos.getNombre().trim());
        return repo.save(datos);
    }
}
