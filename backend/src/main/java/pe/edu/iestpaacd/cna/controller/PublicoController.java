package pe.edu.iestpaacd.cna.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.iestpaacd.cna.dto.IdentidadDto;
import pe.edu.iestpaacd.cna.dto.InscripcionRequest;
import pe.edu.iestpaacd.cna.model.Convocatoria;
import pe.edu.iestpaacd.cna.model.ProgramaEstudio;
import pe.edu.iestpaacd.cna.service.*;

@RestController
@RequestMapping("/api/public")
public class PublicoController {

    private final IdentidadService identidad;
    private final ProgramaService programas;
    private final ConvocatoriaService convocatorias;
    private final InscripcionService inscripciones;

    public PublicoController(IdentidadService identidad, ProgramaService programas,
            ConvocatoriaService convocatorias, InscripcionService inscripciones) {
        this.identidad = identidad;
        this.programas = programas;
        this.convocatorias = convocatorias;
        this.inscripciones = inscripciones;
    }

    @GetMapping("/dni/{dni}")
    public IdentidadDto dni(@PathVariable String dni) {
        return identidad.consultar(dni);
    }

    @GetMapping("/programas")
    public List<ProgramaEstudio> programas() {
        return programas.activos();
    }

    @GetMapping("/convocatoria")
    public Convocatoria convocatoria() {
        return convocatorias.vigente();
    }

    @PostMapping("/inscripciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> registrar(@Valid @RequestBody InscripcionRequest req) {
        return Map.of("codigo", inscripciones.registrar(req), "mensaje", "Inscripción registrada correctamente.");
    }
}
