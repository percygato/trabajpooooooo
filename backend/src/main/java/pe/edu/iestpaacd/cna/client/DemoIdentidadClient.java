package pe.edu.iestpaacd.cna.client;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import pe.edu.iestpaacd.cna.dto.IdentidadDto;

/** Datos ficticios para probar sin token (DNI_PROVIDER=demo). No usar en la entrega final. */
@Component
@ConditionalOnProperty(name = "dni.provider", havingValue = "demo")
public class DemoIdentidadClient implements IdentidadClient {
    @Override
    public IdentidadDto consultar(String dni) {
        return new IdentidadDto(dni, "POSTULANTE DEMO", "DE PRUEBA");
    }
}
