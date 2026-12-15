package pe.edu.iestpaacd.cna.service;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import pe.edu.iestpaacd.cna.dto.ActualizarRequest;
import pe.edu.iestpaacd.cna.dto.IdentidadDto;
import pe.edu.iestpaacd.cna.dto.InscripcionDto;
import pe.edu.iestpaacd.cna.dto.InscripcionRequest;
import pe.edu.iestpaacd.cna.exception.ApiException;
import pe.edu.iestpaacd.cna.model.*;
import pe.edu.iestpaacd.cna.repository.*;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripciones;
    private final PostulanteRepository postulantes;
    private final ProgramaRepository programas;
    private final ConvocatoriaRepository convocatorias;
    private final IdentidadService identidad;
    private final ProgramaService programaService;
    private final ConvocatoriaService convocatoriaService;

    public InscripcionService(InscripcionRepository inscripciones, PostulanteRepository postulantes,
            ProgramaRepository programas, ConvocatoriaRepository convocatorias, IdentidadService identidad,
            ProgramaService programaService, ConvocatoriaService convocatoriaService) {
        this.inscripciones = inscripciones;
        this.postulantes = postulantes;
        this.programas = programas;
        this.convocatorias = convocatorias;
        this.identidad = identidad;
        this.programaService = programaService;
        this.convocatoriaService = convocatoriaService;
    }

    public String registrar(InscripcionRequest req) {
        Convocatoria convocatoria = convocatoriaService.vigente();
        ProgramaEstudio programa = programaService.activo(req.programaId());
        Postulante p = postulantes.findByDni(req.dni()).orElse(null);
        if (p != null && inscripciones.findByPostulanteIdAndConvocatoriaId(p.getId(), convocatoria.getId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Ese DNI ya tiene una inscripción en esta convocatoria. Si necesitas cambios, acércate al instituto.");
        }
        IdentidadDto datos = identidad.consultar(req.dni());
        if (p == null) p = new Postulante();
        p.setDni(req.dni());
        p.setNombres(datos.nombres());
        p.setApellidos(datos.apellidos());
        p.setColegio(req.colegio().trim());
        p.setCelular(req.celular());
        p = postulantes.save(p);

        Inscripcion i = new Inscripcion();
        i.setPostulanteId(p.getId());
        i.setProgramaId(programa.getId());
        i.setConvocatoriaId(convocatoria.getId());
        return inscripciones.save(i).getId();
    }

    /** Lista con busqueda (DNI, nombres o apellidos) y filtro por programa. */
    public List<InscripcionDto> listar(String texto, String programaId) {
        Map<String, Postulante> ps = porId(postulantes.findAll(), Postulante::getId);
        Map<String, ProgramaEstudio> prs = porId(programas.findAll(), ProgramaEstudio::getId);
        Map<String, Convocatoria> cs = porId(convocatorias.findAll(), Convocatoria::getId);
        String q = normalizar(texto);
        return inscripciones.findAll().stream()
                .filter(i -> programaId == null || programaId.isBlank() || programaId.equals(i.getProgramaId()))
                .map(i -> aDto(i, ps.get(i.getPostulanteId()), prs.get(i.getProgramaId()), cs.get(i.getConvocatoriaId())))
                .filter(Objects::nonNull)
                .filter(d -> q.isEmpty() || normalizar(d.dni() + " " + d.nombres() + " " + d.apellidos()).contains(q)
                        || normalizar(d.apellidos() + " " + d.nombres()).contains(q))
                .sorted(Comparator.comparing(InscripcionDto::fecha).reversed())
                .toList();
    }

    public InscripcionDto obtener(String id) {
        Inscripcion i = buscar(id);
        return aDto(i, postulantes.findById(i.getPostulanteId()).orElse(null),
                programas.findById(i.getProgramaId()).orElse(null),
                convocatorias.findById(i.getConvocatoriaId()).orElse(null));
    }

    public InscripcionDto actualizar(String id, ActualizarRequest req) {
        Inscripcion i = buscar(id);
        if (!req.programaId().equals(i.getProgramaId())) {
            programaService.activo(req.programaId());
            i.setProgramaId(req.programaId());
        }
        Postulante p = postulantes.findById(i.getPostulanteId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Postulante no encontrado."));
        p.setColegio(req.colegio().trim());
        p.setCelular(req.celular());
        postulantes.save(p);
        inscripciones.save(i);
        return obtener(id);
    }

    public void anular(String id) {
        Inscripcion i = buscar(id);
        i.setEstado(EstadoInscripcion.ANULADA);
        inscripciones.save(i);
    }

    public void eliminar(String id) {
        Inscripcion i = buscar(id);
        inscripciones.delete(i);
        if (!inscripciones.existsByPostulanteId(i.getPostulanteId())) {
            postulantes.deleteById(i.getPostulanteId());
        }
    }

    private Inscripcion buscar(String id) {
        return inscripciones.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inscripción no encontrada."));
    }

    private InscripcionDto aDto(Inscripcion i, Postulante p, ProgramaEstudio pr, Convocatoria c) {
        if (p == null) return null;
        return new InscripcionDto(i.getId(), i.getFecha(), i.getEstado().name(), p.getDni(), p.getNombres(),
                p.getApellidos(), p.getColegio(), p.getCelular(), i.getProgramaId(),
                pr == null ? "-" : pr.getNombre(), c == null ? "-" : c.getNombre());
    }

    private static <T> Map<String, T> porId(List<T> lista, Function<T, String> id) {
        return lista.stream().collect(Collectors.toMap(id, Function.identity()));
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
