# Modelo 04 · Clínica veterinaria

**Nivel:** intermedio
**Diagrama:** [veterinaria.puml](veterinaria.puml)

## Contexto

Una clínica veterinaria lleva el control de las mascotas que atiende y de sus dueños. Cada mascota tiene un único historial clínico. Las mascotas acuden a citas con un veterinario. Cada veterinario puede tener varias especialidades. En una cita se pueden recetar tratamientos con medicamentos del catálogo de la clínica.

## Entidades y atributos

### Propietario → tabla `propietarios`
Persona responsable de la mascota.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| dni | String | Documento de identidad. Es único. |
| nombre, apellidos | String | Nombre completo. |
| telefono | String | Obligatorio, para avisar de citas y urgencias. |
| email | String | Opcional. |

### Mascota → tabla `mascotas`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Nombre del animal. |
| especie | Especie (enum) | `PERRO`, `GATO`, `AVE`, `ROEDOR`, `REPTIL` u `OTRO`. |
| raza | String | Raza (opcional, "Mestizo" si no se conoce). |
| fechaNacimiento | LocalDate | Fecha aproximada de nacimiento. |
| numeroChip | String | Número del microchip identificativo. Es único, pero **puede ser null** (no todas las mascotas tienen chip). |
| peso | Double | Último peso registrado en kg. |

### HistorialClinico → tabla `historiales`
Ficha médica general de la mascota. Hay una por mascota.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | **Es el mismo valor que el id de la mascota** (clave primaria compartida). |
| fechaApertura | LocalDate | Fecha de la primera visita. |
| alergias | String | Alergias conocidas a medicamentos o alimentos. |
| observaciones | String | Notas generales (carácter, enfermedades crónicas…). |

### Veterinario → tabla `veterinarios`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| numColegiado | String | Número de colegiado profesional. Es único. |
| nombre, apellidos | String | Nombre completo. |

### Especialidad → tabla `especialidades`
Catálogo de especialidades: Cirugía, Dermatología, Cardiología, Exóticos…

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Nombre de la especialidad. Es único. |

### Cita → tabla `citas`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| fechaHora | LocalDateTime | Día y hora de la cita. |
| motivo | String | Por qué se pide la cita ("vacunación", "cojera"…). |
| estado | EstadoCita (enum) | `PROGRAMADA`, `REALIZADA`, `CANCELADA` o `NO_PRESENTADO`. |
| diagnostico | String | Lo que concluye el veterinario. Es null hasta que se realiza la cita. |
| precio | BigDecimal | Importe de la consulta. |

### Medicamento → tabla `medicamentos`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Nombre comercial. |
| principioActivo | String | Sustancia activa (por ejemplo "amoxicilina"). |
| precio | BigDecimal | Precio por envase. |

### Tratamiento → tabla `tratamientos`
Receta de un medicamento en una cita concreta.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| dosis | String | Cantidad por toma ("1 comprimido de 250 mg"). |
| frecuencia | String | Cada cuánto ("cada 12 horas"). |
| duracionDias | Integer | Durante cuántos días. |

## Relaciones

| Relación | Cardinalidad | Anotación JPA sugerida | Lado propietario (FK) |
|---|---|---|---|
| Propietario – Mascota | 1 : N | `@OneToMany(mappedBy)` / `@ManyToOne` | Mascota (`propietario_id`) |
| Mascota – HistorialClinico | 1 : 1 obligatoria | `@OneToOne` + `@MapsId` en HistorialClinico | HistorialClinico (su PK es también FK) |
| Mascota – Cita | 1 : N | `@OneToMany` / `@ManyToOne` | Cita (`mascota_id`) |
| Veterinario – Cita | 1 : N | `@ManyToOne` en Cita | Cita (`veterinario_id`) |
| Veterinario – Especialidad | N : M | `@ManyToMany` + `@JoinTable` | Veterinario |
| Cita – Tratamiento | 1 : N composición | `@OneToMany(cascade=ALL, orphanRemoval=true)` | Tratamiento (`cita_id`) |
| Tratamiento – Medicamento | N : 1 | `@ManyToOne` | Tratamiento (`medicamento_id`) |

> **Fíjate:**
> - **@MapsId:** como el historial no puede existir sin su mascota y solo hay uno por mascota, no necesita un id propio: usa el de la mascota como clave primaria y a la vez como clave foránea. Es la forma más eficiente de hacer un 1:1.
> - `Tratamiento` es, otra vez, una relación N:M (Cita–Medicamento) con atributos, así que se convierte en entidad.

## Conceptos JPA que se practican

- `@OneToOne` con clave primaria compartida (`@MapsId`)
- `@ManyToMany` entre catálogos
- Entidad intermedia con composición
- Enums y fechas con hora (`LocalDateTime`)
- Carga perezosa (`FetchType.LAZY`) y `JOIN FETCH`

## Ejercicios propuestos

1. Implementa el modelo usando `@MapsId` para el historial. Comprueba en la base de datos que la tabla `historiales` no tiene una columna de id independiente.
2. Pon todas las `@ManyToOne` en `LAZY` y escribe una consulta que traiga las citas de un día con su mascota, propietario y veterinario **en una sola SELECT** (`JOIN FETCH`).
3. Consulta JPQL: veterinarios que tienen la especialidad "Cirugía".
4. Consulta JPQL: medicamentos recetados a una mascota a lo largo de su historia.
5. Valida que un veterinario no tenga dos citas `PROGRAMADA` a la misma hora.
6. Consulta JPQL: facturación total de cada veterinario en un mes (solo citas `REALIZADA`).
