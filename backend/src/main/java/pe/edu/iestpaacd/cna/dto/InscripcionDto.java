package pe.edu.iestpaacd.cna.dto;

import java.time.Instant;

public record InscripcionDto(String id, Instant fecha, String estado, String dni, String nombres,
        String apellidos, String colegio, String celular, String programaId, String programa,
        String convocatoria) {}
