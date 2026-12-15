package pe.edu.iestpaacd.cna.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import pe.edu.iestpaacd.cna.model.Postulante;

public interface PostulanteRepository extends MongoRepository<Postulante, String> {
    Optional<Postulante> findByDni(String dni);
}
