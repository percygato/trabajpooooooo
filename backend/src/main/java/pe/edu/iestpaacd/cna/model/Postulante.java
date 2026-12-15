package pe.edu.iestpaacd.cna.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("postulantes")
public class Postulante {
    @Id private String id;
    @Indexed(unique = true) private String dni;
    private String nombres;
    private String apellidos;
    private String colegio;
    private String celular;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getColegio() { return colegio; }
    public void setColegio(String colegio) { this.colegio = colegio; }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }
}
