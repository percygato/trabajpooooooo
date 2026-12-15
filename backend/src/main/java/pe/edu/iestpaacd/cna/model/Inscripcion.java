package pe.edu.iestpaacd.cna.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** El indice unico impide dos inscripciones del mismo postulante en una convocatoria. */
@Document("inscripciones")
@CompoundIndex(name = "postulante_convocatoria", def = "{'postulanteId': 1, 'convocatoriaId': 1}", unique = true)
public class Inscripcion {
    @Id private String id;
    private Instant fecha = Instant.now();
    private EstadoInscripcion estado = EstadoInscripcion.REGISTRADA;
    private String postulanteId;
    private String programaId;
    private String convocatoriaId;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Instant getFecha() { return fecha; }
    public void setFecha(Instant fecha) { this.fecha = fecha; }
    public EstadoInscripcion getEstado() { return estado; }
    public void setEstado(EstadoInscripcion estado) { this.estado = estado; }
    public String getPostulanteId() { return postulanteId; }
    public void setPostulanteId(String postulanteId) { this.postulanteId = postulanteId; }
    public String getProgramaId() { return programaId; }
    public void setProgramaId(String programaId) { this.programaId = programaId; }
    public String getConvocatoriaId() { return convocatoriaId; }
    public void setConvocatoriaId(String convocatoriaId) { this.convocatoriaId = convocatoriaId; }
}
