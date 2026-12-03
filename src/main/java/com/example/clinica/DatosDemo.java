package com.example.clinica;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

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

@Component
public class DatosDemo {

	private final PropietarioRepository propietarioRepository;
	private final MascotaRepository mascotaRepository;
	private final VeterinarioRepository veterinarioRepository;
	private final EspecialidadRepository especialidadRepository;
	private final MedicamentoRepository medicamentoRepository;
	private final CitaRepository citaRepository;

	public DatosDemo(PropietarioRepository propietarioRepository, MascotaRepository mascotaRepository,
			VeterinarioRepository veterinarioRepository, EspecialidadRepository especialidadRepository,
			MedicamentoRepository medicamentoRepository, CitaRepository citaRepository) {
		this.propietarioRepository = propietarioRepository;
		this.mascotaRepository = mascotaRepository;
		this.veterinarioRepository = veterinarioRepository;
		this.especialidadRepository = especialidadRepository;
		this.medicamentoRepository = medicamentoRepository;
		this.citaRepository = citaRepository;
	}

	public void cargar() {
		cargarCatalogos();
		cargarClientesYCitas();
	}

	private void cargarCatalogos() {
		if (especialidadRepository.count() > 0) {
			return;
		}
		Especialidad cirugia = especialidadRepository.save(new Especialidad("Cirugía"));
		Especialidad dermatologia = especialidadRepository.save(new Especialidad("Dermatología"));
		Especialidad general = especialidadRepository.save(new Especialidad("Medicina general"));

		Veterinario marta = new Veterinario("COL-0001", "Marta", "Rivas Pérez");
		marta.getEspecialidades().add(general);
		marta.getEspecialidades().add(dermatologia);
		veterinarioRepository.save(marta);

		Veterinario iago = new Veterinario("COL-0002", "Iago", "Fernández Lage");
		iago.getEspecialidades().add(cirugia);
		veterinarioRepository.save(iago);

		medicamentoRepository.save(new Medicamento("Amoxicilina 250", "Amoxicilina", new BigDecimal("12.50")));
		medicamentoRepository.save(new Medicamento("Meloxicam 1.5", "Meloxicam", new BigDecimal("9.90")));
		medicamentoRepository.save(new Medicamento("Apoquel 16", "Oclacitinib", new BigDecimal("38.00")));
		System.out.println("Catálogos cargados.");
	}

	private void cargarClientesYCitas() {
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

		Cita cita = crearCita(piolin, marta, LocalDateTime.of(2026, 10, 14, 17, 0), "Plumas arrancadas",
				EstadoCita.REALIZADA, "Estrés", "45.00");
		anadirTratamiento(cita, amoxicilina, "0.5 ml", "Cada 12 h", 10);
		citaRepository.save(cita);

		citaRepository.save(crearCita(luna, marta, LocalDateTime.of(2026, 11, 5, 10, 0), "Vacunación anual",
				EstadoCita.REALIZADA, "Sin incidencias", "35.00"));

		cita = crearCita(luna, marta, LocalDateTime.of(2026, 11, 18, 11, 30), "Picor en la piel",
				EstadoCita.REALIZADA, "Dermatitis alérgica", "60.00");
		anadirTratamiento(cita, apoquel, "1 comprimido", "Cada 24 h", 14);
		citaRepository.save(cita);

		cita = crearCita(rocky, iago, LocalDateTime.of(2026, 11, 20, 9, 0), "Cojera pata trasera",
				EstadoCita.REALIZADA, "Rotura de ligamento", "120.00");
		anadirTratamiento(cita, meloxicam, "1 comprimido", "Cada 24 h", 7);
		citaRepository.save(cita);

		citaRepository.save(crearCita(rocky, iago, LocalDateTime.of(2026, 11, 28, 18, 0), "Retirada de puntos",
				EstadoCita.REALIZADA, "Cicatrización correcta", "30.00"));
		citaRepository.save(crearCita(nube, iago, LocalDateTime.of(2026, 11, 25, 12, 0), "Revisión",
				EstadoCita.CANCELADA, null, "25.00"));

		citaRepository.save(crearCita(misu, marta, LocalDateTime.of(2026, 12, 3, 10, 0), "Revisión general",
				EstadoCita.PROGRAMADA, null, "30.00"));
		citaRepository.save(crearCita(rocky, iago, LocalDateTime.of(2026, 12, 10, 9, 30), "Control postoperatorio",
				EstadoCita.PROGRAMADA, null, "40.00"));
		System.out.println("Datos de prueba cargados.");
	}

	private Mascota crearMascota(Propietario propietario, String nombre, Especie especie, String raza,
			LocalDate nacimiento, String chip, double peso, String alergias) {
		Mascota mascota = new Mascota(nombre, especie, raza, nacimiento, chip, peso);
		mascota.setPropietario(propietario);
		mascota.setHistorial(new HistorialClinico(LocalDate.now(), alergias, ""));
		return mascotaRepository.save(mascota);
	}

	private Cita crearCita(Mascota mascota, Veterinario veterinario, LocalDateTime fechaHora, String motivo,
			EstadoCita estado, String diagnostico, String precio) {
		Cita cita = new Cita(fechaHora, motivo, estado, diagnostico, new BigDecimal(precio));
		cita.setMascota(mascota);
		cita.setVeterinario(veterinario);
		return cita;
	}

	private void anadirTratamiento(Cita cita, Medicamento medicamento, String dosis, String frecuencia, int dias) {
		Tratamiento tratamiento = new Tratamiento(dosis, frecuencia, dias);
		tratamiento.setMedicamento(medicamento);
		cita.addTratamiento(tratamiento);
	}
}
