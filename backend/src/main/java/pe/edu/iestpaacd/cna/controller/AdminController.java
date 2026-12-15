package pe.edu.iestpaacd.cna.controller;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.iestpaacd.cna.dto.ActualizarRequest;
import pe.edu.iestpaacd.cna.dto.InscripcionDto;
import pe.edu.iestpaacd.cna.model.Convocatoria;
import pe.edu.iestpaacd.cna.model.ProgramaEstudio;
import pe.edu.iestpaacd.cna.service.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final InscripcionService inscripciones;
    private final ProgramaService programas;
    private final ConvocatoriaService convocatorias;
    private final ExportService export;

    public AdminController(InscripcionService inscripciones, ProgramaService programas,
            ConvocatoriaService convocatorias, ExportService export) {
        this.inscripciones = inscripciones;
        this.programas = programas;
        this.convocatorias = convocatorias;
        this.export = export;
    }

    @GetMapping("/yo")
    public Map<String, String> yo(Authentication auth) {
        String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return Map.of("usuario", auth.getName(), "rol", rol);
    }

    @GetMapping("/inscripciones")
    public List<InscripcionDto> listar(@RequestParam(required = false) String q,
            @RequestParam(required = false) String programaId) {
        return inscripciones.listar(q, programaId);
    }

    @GetMapping("/inscripciones/{id}")
    public InscripcionDto obtener(@PathVariable String id) {
        return inscripciones.obtener(id);
    }

    @PutMapping("/inscripciones/{id}")
    public InscripcionDto actualizar(@PathVariable String id, @Valid @RequestBody ActualizarRequest req) {
        return inscripciones.actualizar(id, req);
    }

    @PatchMapping("/inscripciones/{id}/anular")
    public void anular(@PathVariable String id) {
        inscripciones.anular(id);
    }

    @DeleteMapping("/inscripciones/{id}")
    public void eliminar(@PathVariable String id) {
        inscripciones.eliminar(id);
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> excel(@RequestParam(required = false) String q,
            @RequestParam(required = false) String programaId) throws IOException {
        return archivo(export.excel(inscripciones.listar(q, programaId)), "postulantes.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> pdf(@RequestParam(required = false) String q,
            @RequestParam(required = false) String programaId) throws Exception {
        return archivo(export.pdf(inscripciones.listar(q, programaId)), "postulantes.pdf", "application/pdf");
    }

    @GetMapping("/programas")
    public List<ProgramaEstudio> programas() {
        return programas.todos();
    }

    @PostMapping("/programas")
    public ProgramaEstudio crearPrograma(@RequestBody ProgramaEstudio p) {
        return programas.guardar(null, p);
    }

    @PutMapping("/programas/{id}")
    public ProgramaEstudio editarPrograma(@PathVariable String id, @RequestBody ProgramaEstudio p) {
        return programas.guardar(id, p);
    }

    @GetMapping("/convocatorias")
    public List<Convocatoria> convocatorias() {
        return convocatorias.listar();
    }

    @PostMapping("/convocatorias")
    public Convocatoria crearConvocatoria(@RequestBody Convocatoria c) {
        return convocatorias.guardar(null, c);
    }

    @PutMapping("/convocatorias/{id}")
    public Convocatoria editarConvocatoria(@PathVariable String id, @RequestBody Convocatoria c) {
        return convocatorias.guardar(id, c);
    }

    private ResponseEntity<byte[]> archivo(byte[] datos, String nombre, String tipo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(MediaType.parseMediaType(tipo))
                .body(datos);
    }
}
