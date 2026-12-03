package com.example.clinica;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.clinica.dto.IngresosPorVeterinarioDTO;
import com.example.clinica.model.Cita;
import com.example.clinica.model.Especialidad;
import com.example.clinica.model.EstadoCita;
import com.example.clinica.model.Mascota;
import com.example.clinica.model.Medicamento;
import com.example.clinica.model.Propietario;
import com.example.clinica.model.Tratamiento;
import com.example.clinica.model.Veterinario;
import com.example.clinica.repository.CitaRepository;
import com.example.clinica.repository.EspecialidadRepository;
import com.example.clinica.repository.MascotaRepository;
import com.example.clinica.repository.MedicamentoRepository;
import com.example.clinica.repository.PropietarioRepository;
import com.example.clinica.repository.VeterinarioRepository;

@SpringBootApplication
public class ClinicaApplication implements CommandLineRunner {

	private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final PropietarioRepository propietarioRepository;
	private final MascotaRepository mascotaRepository;
	private final VeterinarioRepository veterinarioRepository;
	private final EspecialidadRepository especialidadRepository;
	private final MedicamentoRepository medicamentoRepository;
	private final CitaRepository citaRepository;
	private final DatosDemo datosDemo;

	private final Scanner sc = new Scanner(System.in);

	public ClinicaApplication(PropietarioRepository propietarioRepository, MascotaRepository mascotaRepository,
			VeterinarioRepository veterinarioRepository, EspecialidadRepository especialidadRepository,
			MedicamentoRepository medicamentoRepository, CitaRepository citaRepository, DatosDemo datosDemo) {
		this.propietarioRepository = propietarioRepository;
		this.mascotaRepository = mascotaRepository;
		this.veterinarioRepository = veterinarioRepository;
		this.especialidadRepository = especialidadRepository;
		this.medicamentoRepository = medicamentoRepository;
		this.citaRepository = citaRepository;
		this.datosDemo = datosDemo;
	}

	public static void main(String[] args) {
		SpringApplication.run(ClinicaApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		datosDemo.cargar();

		int opcion;
		do {
			mostrarMenu();
			opcion = leerEntero("Opción: ");

			switch (opcion) {
				case 1 -> registrarPropietario();
				case 2 -> listarPropietarios();
				case 3 -> buscarMascotas();
				case 4 -> veterinariosPorEspecialidad(); // ej. 3
				case 5 -> medicamentosDeMascota(); // ej. 4
				case 6 -> facturacionMensual(); // ej. 6
				case 7 -> registrarCita(); // ej. 5 (validación)
				case 8 -> listarCitasMascota();
				case 9 -> citasDelDia(); // ej. 2
				case 10 -> demoCargaPerezosa();
				case 0 -> System.out.println("Hasta pronto");
				default -> System.out.println("Opción no válida");
			}
		} while (opcion != 0);
	}

	private void mostrarMenu() {
		System.out.println("""

				===== CLÍNICA VETERINARIA =====
				1. Registrar propietario
				2. Listar propietarios (con sus mascotas)
				3. Buscar mascotas por nombre
				4. Veterinarios por especialidad [JPQL ej. 3]
				5. Medicamentos recetados a una mascota [JPQL ej. 4]
				6. Facturación de cada veterinario en un mes [JPQL ej. 6]
				7. Registrar cita [validación ej. 5]
				8. Listar citas de una mascota
				9. Citas de un día (JOIN FETCH) [JPQL ej. 2]
				10. Demo de carga perezosa (LAZY)
				0. Salir
				""");
	}

	private void registrarPropietario() {
		String dni = leerTexto("DNI: ");
		if (propietarioRepository.findByDni(dni).isPresent()) {
			System.out.println("Ya existe un propietario con ese DNI.");
			return;
		}
		Propietario propietario = new Propietario(dni, leerTexto("Nombre: "), leerTexto("Apellidos: "),
				leerTexto("Teléfono: "), leerTexto("Email: "));
		propietarioRepository.save(propietario);
		System.out.println("Guardado: " + propietario);
	}

	private void listarPropietarios() {
		for (Propietario propietario : propietarioRepository.findAllConMascotas()) {
			System.out.println(propietario);
			for (Mascota mascota : propietario.getMascotas()) {
				System.out.println("    - " + mascota);
			}
		}
	}

	private void buscarMascotas() {
		List<Mascota> mascotas = mascotaRepository.buscarPorNombre(leerTexto("Texto a buscar: "));
		if (mascotas.isEmpty()) {
			System.out.println("Sin resultados.");
		}
		for (Mascota mascota : mascotas) {
			System.out.println(mascota);
		}
	}

	// Ejercicio 3: veterinarios con una especialidad
	// (VeterinarioRepository.findByEspecialidad)
	private void veterinariosPorEspecialidad() {
		for (Especialidad e : especialidadRepository.findAll()) {
			System.out.println("  " + e.getId() + ". " + e.getNombre());
		}
		Especialidad especialidad = especialidadRepository.findById(leerLong("Elige especialidad (id): "))
				.orElse(null);
		if (especialidad == null) {
			System.out.println("No existe esa especialidad.");
			return;
		}
		List<Veterinario> veterinarios = veterinarioRepository.findByEspecialidad(especialidad.getNombre());
		if (veterinarios.isEmpty()) {
			System.out.println("Ningún veterinario con esa especialidad.");
		}
		for (Veterinario veterinario : veterinarios) {
			System.out.println(veterinario);
		}
	}

	// Ejercicio 4: medicamentos recetados a una mascota
	// (MedicamentoRepository.findRecetadosAMascota)
	private void medicamentosDeMascota() {
		List<Medicamento> medicamentos = medicamentoRepository
				.findRecetadosAMascota(leerLong("Id de la mascota: "));
		if (medicamentos.isEmpty()) {
			System.out.println("Esa mascota no tiene medicamentos recetados.");
		}
		for (Medicamento medicamento : medicamentos) {
			System.out.println(medicamento);
		}
	}

	// Ejercicio 6: facturación por veterinario en un mes
	// (CitaRepository.facturacionPorVeterinario)
	private void facturacionMensual() {
		YearMonth mes;
		try {
			mes = YearMonth.parse(leerTexto("Mes (yyyy-MM): "));
		} catch (DateTimeParseException e) {
			System.out.println("Formato no válido (ej. 2026-11).");
			return;
		}
		LocalDateTime inicioMes = mes.atDay(1).atStartOfDay();
		LocalDateTime inicioMesSiguiente = inicioMes.plusMonths(1);

		List<IngresosPorVeterinarioDTO> resultado = citaRepository.facturacionPorVeterinario(EstadoCita.REALIZADA,
				inicioMes, inicioMesSiguiente);
		if (resultado.isEmpty()) {
			System.out.println("No hay citas realizadas en " + mes + ".");
		}
		for (IngresosPorVeterinarioDTO fila : resultado) {
			System.out.println(fila.nombre() + " " + fila.apellidos() + ": " + fila.numCitas() + " citas, "
					+ fila.total() + " €");
		}
	}

	// Ejercicio 2: citas de un día con mascota, propietario y veterinario en una
	// sola SELECT
	// (CitaRepository.findCitasDelDia). Fíjate en la consola: show-sql muestra UNA
	// sola consulta.
	private void citasDelDia() {
		LocalDate dia;
		try {
			dia = LocalDate.parse(leerTexto("Día (yyyy-MM-dd): "));
		} catch (DateTimeParseException e) {
			System.out.println("Formato no válido (ej. 2026-11-20).");
			return;
		}
		LocalDateTime inicioDia = dia.atStartOfDay();
		LocalDateTime inicioDiaSiguiente = inicioDia.plusDays(1);

		List<Cita> citas = citaRepository.findCitasDelDia(inicioDia, inicioDiaSiguiente);
		if (citas.isEmpty()) {
			System.out.println("No hay citas ese día.");
		}
		for (Cita cita : citas) {
			// mascota, propietario y veterinario ya están cargados gracias al JOIN FETCH
			System.out.println(cita.getFechaHora().toLocalTime() + " | " + cita.getMotivo() + " | mascota: "
					+ cita.getMascota().getNombre() + " | propietario: "
					+ cita.getMascota().getPropietario().getNombre()
					+ " | veterinario: " + cita.getVeterinario().getNombre());
		}
	}

	private void registrarCita() {
		Mascota mascota = mascotaRepository.findById(leerLong("Id de la mascota: ")).orElse(null);
		if (mascota == null) {
			System.out.println("No existe esa mascota.");
			return;
		}

		for (Veterinario v : veterinarioRepository.findAll()) {
			System.out.println("  " + v);
		}
		Veterinario veterinario = veterinarioRepository.findById(leerLong("Id del veterinario: ")).orElse(null);
		if (veterinario == null) {
			System.out.println("No existe ese veterinario.");
			return;
		}

		LocalDateTime fechaHora = leerFechaHora("Fecha y hora (yyyy-MM-dd HH:mm): ");
		if (fechaHora == null) {
			System.out.println("Formato de fecha no válido.");
			return;
		}

		// Ejercicio 5: un veterinario no puede tener dos citas PROGRAMADA a la misma
		// hora
		long citasEnEsaHora = citaRepository.contarCitasDelVeterinario(veterinario.getId(), fechaHora,
				EstadoCita.PROGRAMADA);
		if (citasEnEsaHora > 0) {
			System.out.println("El veterinario " + veterinario.getNombre() + " ya tiene una cita programada el "
					+ fechaHora.format(FORMATO_FECHA_HORA) + ". Elige otra hora u otro veterinario.");
			return;
		}

		Cita cita = new Cita(fechaHora, leerTexto("Motivo: "), EstadoCita.PROGRAMADA, null,
				leerDecimal("Precio (€): "));
		cita.setMascota(mascota);
		cita.setVeterinario(veterinario);

		if (leerTexto("¿Añadir un tratamiento? (s/n): ").equalsIgnoreCase("s")) {
			pedirTratamiento(cita);
		}

		// cascade = ALL: al guardar la cita se guardan también sus tratamientos
		citaRepository.save(cita);
		System.out.println("Cita guardada: " + cita);
	}

	private void pedirTratamiento(Cita cita) {
		for (Medicamento m : medicamentoRepository.findAll()) {
			System.out.println("  " + m);
		}
		Medicamento medicamento = medicamentoRepository.findById(leerLong("Id del medicamento: ")).orElse(null);
		if (medicamento == null) {
			System.out.println("No existe ese medicamento: la cita se guardará sin tratamiento.");
			return;
		}
		Tratamiento tratamiento = new Tratamiento(leerTexto("Dosis: "), leerTexto("Frecuencia: "),
				leerEntero("Duración (días): "));
		tratamiento.setMedicamento(medicamento);
		cita.addTratamiento(tratamiento);
	}

	private void listarCitasMascota() {
		List<Cita> citas = citaRepository.findDetalleByMascotaId(leerLong("Id de la mascota: "));
		if (citas.isEmpty()) {
			System.out.println("Esa mascota no tiene citas.");
		}
		for (Cita cita : citas) {
			System.out.println(cita + " con " + cita.getVeterinario());
			for (Tratamiento tratamiento : cita.getTratamientos()) {
				System.out.println("    * " + tratamiento.getMedicamento().getNombre() + " - " + tratamiento);
			}
		}
	}

	// ============================================================ DEMO DE CARGA
	// PEREZOSA

	// Muestra el problema (LazyInitializationException) y la solución (JOIN FETCH)
	private void demoCargaPerezosa() {
		List<Cita> citas = citaRepository.findAll();
		if (citas.isEmpty()) {
			System.out.println("No hay citas para la demo.");
			return;
		}
		Cita cita = citas.get(0);

		System.out.println("1) Cita cargada con findAll(): " + cita);
		System.out.println("   Su mascota es LAZY: todavía no se ha leído de la BD. Intentamos usarla...");
		try {
			System.out.println("   Mascota: " + cita.getMascota().getNombre());
		} catch (LazyInitializationException e) {
			System.out.println("   ERROR LazyInitializationException: la sesión ya se cerró y la mascota no se cargó.");
		}

		System.out
				.println("2) Misma cita, pero con JOIN FETCH (mascota, propietario y veterinario en la misma SELECT):");
		LocalDateTime inicioDia = cita.getFechaHora().toLocalDate().atStartOfDay();
		List<Cita> delDia = citaRepository.findCitasDelDia(inicioDia, inicioDia.plusDays(1));
		Cita citaCompleta = delDia.get(0);
		System.out.println("   Mascota: " + citaCompleta.getMascota().getNombre());
		System.out.println("   Propietario: " + citaCompleta.getMascota().getPropietario().getNombre());
		System.out.println("   Veterinario: " + citaCompleta.getVeterinario().getNombre());
	}

	private String leerTexto(String mensaje) {
		System.out.print(mensaje);
		System.out.flush();
		return sc.hasNextLine() ? sc.nextLine().trim() : "";
	}

	private int leerEntero(String mensaje) {
		return (int) leerLong(mensaje);
	}

	private long leerLong(String mensaje) {
		while (true) {
			System.out.print(mensaje);
			System.out.flush();
			if (!sc.hasNextLine()) {
				return 0;
			}
			try {
				return Long.parseLong(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Introduce un número entero.");
			}
		}
	}

	private BigDecimal leerDecimal(String mensaje) {
		while (true) {
			String texto = leerTexto(mensaje).replace(',', '.');
			if (texto.isEmpty()) {
				return BigDecimal.ZERO;
			}
			try {
				return new BigDecimal(texto);
			} catch (NumberFormatException e) {
				System.out.println("Introduce un número (ej. 12.50).");
			}
		}
	}

	private LocalDateTime leerFechaHora(String mensaje) {
		try {
			return LocalDateTime.parse(leerTexto(mensaje), FORMATO_FECHA_HORA);
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}