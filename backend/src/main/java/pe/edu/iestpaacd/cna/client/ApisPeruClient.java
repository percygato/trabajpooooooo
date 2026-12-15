package pe.edu.iestpaacd.cna.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pe.edu.iestpaacd.cna.dto.IdentidadDto;
import pe.edu.iestpaacd.cna.exception.ApiException;

/** Proveedor tercero (apisperu.com). No es el servicio oficial de RENIEC. */
@Component
@ConditionalOnProperty(name = "dni.provider", havingValue = "apisperu", matchIfMissing = true)
public class ApisPeruClient implements IdentidadClient {

    private static final Logger log = LoggerFactory.getLogger(ApisPeruClient.class);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Respuesta(Boolean success, String nombres, String apellidoPaterno, String apellidoMaterno) {}

    private final RestClient http;
    private final String token;

    public ApisPeruClient(@Value("${dni.url}") String url, @Value("${dni.token}") String token) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(8));
        this.http = RestClient.builder().baseUrl(url).requestFactory(factory).build();
        this.token = token;
    }

    @Override
    public IdentidadDto consultar(String dni) {
        if (token.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Falta configurar DNI_TOKEN en el archivo .env");
        }
        Respuesta r;
        try {
            r = http.get().uri("/{dni}?token={token}", dni, token).retrieve().body(Respuesta.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw noEncontrado();
        } catch (RestClientException e) {
            // No se registra la excepcion completa porque la URL contiene el token
            log.warn("Fallo la consulta de identidad: {}", e.getClass().getSimpleName());
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de consulta de DNI no está disponible. Inténtalo en unos minutos.");
        }
        if (r == null || Boolean.FALSE.equals(r.success()) || r.nombres() == null || r.nombres().isBlank()) {
            throw noEncontrado();
        }
        String apellidos = ((r.apellidoPaterno() == null ? "" : r.apellidoPaterno()) + " "
                + (r.apellidoMaterno() == null ? "" : r.apellidoMaterno())).trim();
        return new IdentidadDto(dni, r.nombres().trim(), apellidos);
    }

    private ApiException noEncontrado() {
        return new ApiException(HttpStatus.NOT_FOUND, "No se encontraron datos para ese DNI.");
    }
}
