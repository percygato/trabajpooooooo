package pe.edu.iestpaacd.cna.client;

import pe.edu.iestpaacd.cna.dto.IdentidadDto;

public interface IdentidadClient {
    IdentidadDto consultar(String dni);
}
