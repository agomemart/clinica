package com.example.clinica;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.clinica.model.Cita;
import com.example.clinica.model.Especialidad;
import com.example.clinica.model.Especie;
import com.example.clinica.model.EstadoCita;
import com.example.clinica.model.HistorialClinico;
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

	private final Scanner sc = new Scanner(System.in);

	public ClinicaApplication(PropietarioRepository propietarioRepository, MascotaRepository mascotaRepository,
			VeterinarioRepository veterinarioRepository, EspecialidadRepository especialidadRepository,
			MedicamentoRepository medicamentoRepository, CitaRepository citaRepository) {
		this.propietarioRepository = propietarioRepository;
		this.mascotaRepository = mascotaRepository;
		this.veterinarioRepository = veterinarioRepository;
		this.especialidadRepository = especialidadRepository;
		this.medicamentoRepository = medicamentoRepository;
		this.citaRepository = citaRepository;
	}

	private void cargarDatosIniciales() {
		if (especialidadRepository.count() > 0) {
			return;
		}
		Especialidad cirugia = especialidadRepository.save(new Especialidad("Cirugía"));
		Especialidad dermatologia = especialidadRepository.save(new Especialidad("Dermatología"));
		Especialidad general = especialidadRepository.save(new Especialidad("Medicina general"));

		Veterinario v1 = new Veterinario("COL-0001", "Marta", "Rivas Pérez");
		v1.getEspecialidades().add(general);
		v1.getEspecialidades().add(dermatologia);
		veterinarioRepository.save(v1);

		Veterinario v2 = new Veterinario("COL-0002", "Iago", "Fernández Lage");
		v2.getEspecialidades().add(cirugia);
		veterinarioRepository.save(v2);

		medicamentoRepository.save(new Medicamento("Amoxicilina 250", "Amoxicilina", new BigDecimal("12.50")));
		medicamentoRepository.save(new Medicamento("Meloxicam 1.5", "Meloxicam", new BigDecimal("9.90")));
		medicamentoRepository.save(new Medicamento("Apoquel 16", "Oclacitinib", new BigDecimal("38.00")));
		System.out.println("Datos iniciales cargados.");
	}

	private void cargarDatosDemo() {
		if (propietarioRepository.count() > 0) {
			return;
		}
		Veterinario marta = veterinarioRepository.findByNumColegiado("COL-0001").orElse(null);
		Veterinario iago = veterinarioRepository.findByNumColegiado("COL-0002").orElse(null);
		if (marta == null || iago == null) {
			return;
		}
		Medicamento amoxicilina = medicamentoRepository.findByNombreContainingIgnoreCase("amoxicilina").get(0);
		Medicamento meloxicam = medicamentoRepository.findByNombreContainingIgnoreCase("meloxicam").get(0);
		Medicamento apoquel = medicamentoRepository.findByNombreContainingIgnoreCase("apoquel").get(0);

		Propietario lucia = propietarioRepository
				.save(new Propietario("11111111A", "Lucía", "Martín García", "600111222", "lucia@mail.com"));
		Propietario pablo = propietarioRepository
				.save(new Propietario("22222222B", "Pablo", "Souto Lema", "600333444", "pablo@mail.com"));
		Propietario carmen = propietarioRepository
				.save(new Propietario("33333333C", "Carmen", "Vidal Rey", "600555666", "carmen@mail.com"));

		Mascota luna = crearMascota(lucia, "Luna", Especie.PERRO, "Labrador", LocalDate.of(2020, 3, 15),
				"985100000000001", 28.5, "Penicilina");
		Mascota misu = crearMascota(lucia, "Misu", Especie.GATO, "Común europeo", LocalDate.of(2022, 7, 1),
				"985100000000002", 4.2, "");
		Mascota rocky = crearMascota(pablo, "Rocky", Especie.PERRO, "Pastor alemán", LocalDate.of(2019, 11, 20),
				"985100000000003", 34.0, "");
		Mascota piolin = crearMascota(carmen, "Piolín", Especie.AVE, "Canario", LocalDate.of(2024, 5, 10),
				"985100000000004", 0.02, "");
		Mascota nube = crearMascota(carmen, "Nube", Especie.GATO, "Persa", LocalDate.of(2021, 1, 30),
				"985100000000005", 5.1, "Pollo");

		// Octubre 2026
		Cita c = cita(piolin, marta, LocalDateTime.of(2026, 10, 14, 17, 0), "Plumas arrancadas", EstadoCita.REALIZADA,
				"Estrés", "45.00");
		tratamiento(c, amoxicilina, "0.5 ml", "Cada 12 h", 10);
		citaRepository.save(c);

		// Noviembre 2026: Marta 2 citas (95.00), Iago 2 citas (150.00)
		citaRepository.save(cita(luna, marta, LocalDateTime.of(2026, 11, 5, 10, 0), "Vacunación anual",
				EstadoCita.REALIZADA, "Sin incidencias", "35.00"));
		c = cita(luna, marta, LocalDateTime.of(2026, 11, 18, 11, 30), "Picor en la piel", EstadoCita.REALIZADA,
				"Dermatitis alérgica", "60.00");
		tratamiento(c, apoquel, "1 comprimido", "Cada 24 h", 14);
		citaRepository.save(c);
		c = cita(rocky, iago, LocalDateTime.of(2026, 11, 20, 9, 0), "Cojera pata trasera", EstadoCita.REALIZADA,
				"Rotura de ligamento", "120.00");
		tratamiento(c, meloxicam, "1 comprimido", "Cada 24 h", 7);
		citaRepository.save(c);
		citaRepository.save(cita(rocky, iago, LocalDateTime.of(2026, 11, 28, 18, 0), "Retirada de puntos",
				EstadoCita.REALIZADA, "Cicatrización correcta", "30.00"));
		citaRepository.save(cita(nube, iago, LocalDateTime.of(2026, 11, 25, 12, 0), "Revisión", EstadoCita.CANCELADA,
				null, "25.00"));

		// Diciembre 2026: citas futuras
		citaRepository.save(cita(misu, marta, LocalDateTime.of(2026, 12, 3, 10, 0), "Revisión general",
				EstadoCita.PROGRAMADA, null, "30.00"));
		citaRepository.save(cita(rocky, iago, LocalDateTime.of(2026, 12, 10, 9, 30), "Control postoperatorio",
				EstadoCita.PROGRAMADA, null, "40.00"));
		System.out.println("Datos de prueba cargados.");
	}

	private Mascota crearMascota(Propietario propietario, String nombre, Especie especie, String raza,
			LocalDate nacimiento, String chip, double peso, String alergias) {
		Mascota m = new Mascota(nombre, especie, raza, nacimiento, chip, peso);
		m.setPropietario(propietario);
		m.setHistorial(new HistorialClinico(LocalDate.now(), alergias, ""));
		return mascotaRepository.save(m);
	}

	private Cita cita(Mascota mascota, Veterinario vet, LocalDateTime fechaHora, String motivo, EstadoCita estado,
			String diagnostico, String precio) {
		Cita c = new Cita(fechaHora, motivo, estado, diagnostico, new BigDecimal(precio));
		c.setMascota(mascota);
		c.setVeterinario(vet);
		return c;
	}

	private void tratamiento(Cita cita, Medicamento medicamento, String dosis, String frecuencia, int dias) {
		Tratamiento t = new Tratamiento(dosis, frecuencia, dias);
		t.setMedicamento(medicamento);
		cita.addTratamiento(t);
	}

	private void listarPropietarios() {
		for (Propietario p : propietarioRepository.findAllConMascotas()) {
			System.out.println(p);
			for (Mascota m : p.getMascotas()) {
				System.out.println("    - " + m);
			}
		}
	}

	private void registrarPropietario() {
		String dni = leerTexto("DNI: ");
		if (propietarioRepository.findByDni(dni).isPresent()) {
			System.out.println("Ya existe un propietario con ese DNI.");
			return;
		}
		Propietario p = new Propietario(dni, leerTexto("Nombre: "), leerTexto("Apellidos: "),
				leerTexto("Teléfono: "), leerTexto("Email: "));
		propietarioRepository.save(p);
		System.out.println("Guardado: " + p);
	}

	private void buscarMascotas() {
		List<Mascota> mascotas = mascotaRepository.buscarPorNombre(leerTexto("Texto a buscar: "));
		if (mascotas.isEmpty()) {
			System.out.println("Sin resultados.");
		}
		mascotas.forEach(System.out::println);
	}

	private void veterinariosPorEspecialidad() {
		String especialidad = leerTexto("Especialidad (ej. Cirugía): ");
		List<Veterinario> vet = veterinarioRepository.findByEspecialidad(especialidad);
		if (vet.isEmpty()) {
			System.out.println("Ningún veterinario con esa especialidad.");
		}
		vet.forEach(System.out::println);
	}

	private void mostrarMenu() {
		System.out.println("""
				===== CLÍNICA VETERINARIA =====
				1. Registrar propietario
				2. Listar propietarios (con sus mascotas)
				3. Buscar mascotas por nombre
				4. Veterinarios por especialidad
				0. Salir
				""");
	}

	private int leerEntero(String mensaje) {
		while (true) {
			if (!sc.hasNextLine()) {
				return 0;
			}
			System.out.print(mensaje);
			try {
				return Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Introduce un número entero.");
			}
		}
	}

	private String leerTexto(String mensaje) {
		System.out.print(mensaje);
		return sc.hasNextLine() ? sc.nextLine().trim() : "";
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

	private LocalDate leerFecha(String mensaje) {
		while (true) {
			String texto = leerTexto(mensaje);
			if (texto.isEmpty()) {
				return null;
			}
			try {
				return LocalDate.parse(texto);
			} catch (DateTimeParseException e) {
				System.out.println("Formato no válido (yyyy-MM-dd).");
			}
		}
	}

	public static void main(String[] args) {
		SpringApplication.run(ClinicaApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		cargarDatosIniciales();
		cargarDatosDemo();

		int opcion;
		do {
			mostrarMenu();
			opcion = leerEntero("Opción: ");

			switch (opcion) {
				case 1 -> registrarPropietario();
				case 2 -> listarPropietarios();
				case 3 -> buscarMascotas();
				case 4 -> veterinariosPorEspecialidad();
				case 0 -> System.out.println("Hasta pronto");
				default -> System.out.println("Opción no válida");
			}

		} while (opcion != 0);
	}

}
