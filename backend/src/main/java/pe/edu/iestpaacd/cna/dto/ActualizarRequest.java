package pe.edu.iestpaacd.cna.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActualizarRequest(
        @NotBlank(message = "Selecciona un programa de estudios") String programaId,
        @NotBlank(message = "El colegio es obligatorio") @Size(min = 3, max = 120) String colegio,
        @NotBlank @Pattern(regexp = "9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9") String celular) {}
