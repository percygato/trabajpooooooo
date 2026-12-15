package pe.edu.iestpaacd.cna.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Los nombres NO se reciben del navegador: el backend los obtiene del servicio de identidad. */
public record InscripcionRequest(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos") String dni,
        @NotBlank(message = "Selecciona un programa de estudios") String programaId,
        @NotBlank(message = "El colegio es obligatorio")
        @Size(min = 3, max = 120, message = "El colegio debe tener entre 3 y 120 caracteres") String colegio,
        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9") String celular) {}
