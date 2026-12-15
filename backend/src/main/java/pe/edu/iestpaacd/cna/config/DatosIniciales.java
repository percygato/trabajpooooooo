package pe.edu.iestpaacd.cna.config;

import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.iestpaacd.cna.model.*;
import pe.edu.iestpaacd.cna.repository.*;

/** Crea programas, convocatoria y administrador la primera vez. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final ProgramaRepository programas;
    private final ConvocatoriaRepository convocatorias;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    @Value("${app.admin.usuario}") private String usuario;
    @Value("${app.admin.password}") private String password;

    public DatosIniciales(ProgramaRepository programas, ConvocatoriaRepository convocatorias,
            UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.programas = programas;
        this.convocatorias = convocatorias;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (programas.count() == 0) {
            programas.saveAll(List.of("Computación e Informática", "Administración de Empresas",
                            "Enfermería Técnica", "Contabilidad", "Mecánica Automotriz").stream()
                    .map(n -> new ProgramaEstudio(n, "Programa de " + n)).toList());
        }
        if (convocatorias.count() == 0) {
            Convocatoria c = new Convocatoria();
            c.setNombre("CNA 2027-I");
            c.setFechaInicio(LocalDate.now().minusDays(1));
            c.setFechaFin(LocalDate.now().plusMonths(3));
            convocatorias.save(c);
        }
        if (usuarios.count() == 0) {
            if (password.length() < 8) {
                log.warn("No se creó el administrador: define ADMIN_PASSWORD (mínimo 8 caracteres) en .env");
            } else {
                usuarios.save(new Usuario(usuario, encoder.encode(password), "ADMIN"));
                log.info("Administrador creado: {}", usuario);
            }
        }
    }
}
