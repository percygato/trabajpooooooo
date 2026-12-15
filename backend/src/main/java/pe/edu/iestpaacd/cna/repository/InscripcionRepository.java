package pe.edu.iestpaacd.cna.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import pe.edu.iestpaacd.cna.model.Inscripcion;

public interface InscripcionRepository extends MongoRepository<Inscripcion, String> {
    Optional<Inscripcion> findByPostulanteIdAndConvocatoriaId(String postulanteId, String convocatoriaId);
    boolean existsByPostulanteId(String postulanteId);
}
