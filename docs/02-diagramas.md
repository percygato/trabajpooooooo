# Diagramas

## Casos de uso
```mermaid
flowchart LR
  P([Postulante])
  O([Operador])
  A([Administrador])
  API([API de identidad])
  subgraph Sistema CNA
    U1(Consultar identidad por DNI)
    U2(Registrar inscripción)
    U3(Iniciar sesión)
    U4(Listar, buscar y filtrar)
    U5(Actualizar o anular)
    U6(Exportar Excel/PDF)
    U7(Eliminar inscripción)
    U8(Gestionar programas y convocatorias)
  end
  P --> U1 & U2
  U1 --- API
  U2 -. incluye .-> U1
  O --> U3 & U4 & U5 & U6
  A --> U3 & U4 & U5 & U6 & U7 & U8
```

## Clases
```mermaid
classDiagram
  class Postulante { id; dni; nombres; apellidos; colegio; celular }
  class ProgramaEstudio { id; nombre; descripcion; estado }
  class Convocatoria { id; nombre; fechaInicio; fechaFin; estado }
  class Inscripcion { id; fecha; estado; postulanteId; programaId; convocatoriaId }
  class Usuario { id; usuario; password; rol; estado }
  class InscripcionService { registrar(); listar(); actualizar(); anular(); eliminar() }
  class IdentidadService { consultar(dni) }
  class IdentidadClient { <<interface>> consultar(dni) }
  class ApisPeruClient
  class DemoIdentidadClient
  Postulante "1" --> "0..*" Inscripcion
  ProgramaEstudio "1" --> "0..*" Inscripcion
  Convocatoria "1" --> "0..*" Inscripcion
  InscripcionService ..> Inscripcion
  InscripcionService --> IdentidadService
  IdentidadService --> IdentidadClient
  IdentidadClient <|.. ApisPeruClient
  IdentidadClient <|.. DemoIdentidadClient
```

## Arquitectura en capas
```mermaid
flowchart TB
  R[React] -- JSON/HTTP --> C[Controladores REST]
  C --> S[Servicios]
  S --> Re[Repositorios]
  S --> Cl[Cliente RestClient]
  Re --> M[(MongoDB Atlas)]
  Cl --> E[API de identidad]
  Sec[Spring Security] -. protege .-> C
```

## Entidad-relación (colecciones)
```mermaid
erDiagram
  POSTULANTE ||--o{ INSCRIPCION : realiza
  PROGRAMA ||--o{ INSCRIPCION : recibe
  CONVOCATORIA ||--o{ INSCRIPCION : agrupa
  POSTULANTE { string id PK
    string dni UK
    string nombres
    string apellidos
    string colegio
    string celular }
  PROGRAMA { string id PK
    string nombre UK
    string descripcion
    boolean estado }
  CONVOCATORIA { string id PK
    string nombre
    date fechaInicio
    date fechaFin
    boolean estado }
  INSCRIPCION { string id PK
    date fecha
    string estado
    string postulanteId FK
    string programaId FK
    string convocatoriaId FK }
  USUARIO { string id PK
    string usuario UK
    string password
    string rol
    boolean estado }
```

MongoDB no tiene claves foráneas: la integridad la controla la capa de servicios. La unicidad se garantiza
con índices (`dni`, `usuario`, `nombre` y `postulanteId + convocatoriaId`).
