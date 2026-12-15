package pe.edu.iestpaacd.cna.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import pe.edu.iestpaacd.cna.model.Convocatoria;

public interface ConvocatoriaRepository extends MongoRepository<Convocatoria, String> {
    List<Convocatoria> findByEstadoTrue();
}
