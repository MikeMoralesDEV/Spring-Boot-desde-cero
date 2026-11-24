package com.example.p5crud.config;

import com.example.p5crud.modelo.Animal;
import com.example.p5crud.modelo.Especie;
import com.example.p5crud.modelo.EstadoAdopcion;
import com.example.p5crud.modelo.SexoAnimal;
import com.example.p5crud.repositorio.AnimalRepositorio;
import com.example.p5crud.repositorio.EspecieRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Carga datos iniciales al arrancar la aplicación para poder probar desde el primer
 * minuto la paginación, la ordenación y el filtrado sin tener que insertar 30 filas a mano.
 *
 * ¿Por qué CommandLineRunner en lugar de data.sql?
 * Con spring.jpa.hibernate.ddl-auto=update, la base de datos conserva los registros entre
 * reinicios. Un script data.sql con INSERT fijos fallaría en el segundo arranque por
 * duplicar claves únicas. Comprobar count() == 0 hace que la precarga sea idempotente:
 * solo se ejecuta la primera vez que la tabla está vacía.
 */
@Component
public class DatosInicialesRunner implements CommandLineRunner {

	private final EspecieRepositorio especieRepositorio;
	private final AnimalRepositorio animalRepositorio;

	public DatosInicialesRunner(EspecieRepositorio especieRepositorio, AnimalRepositorio animalRepositorio) {
		this.especieRepositorio = especieRepositorio;
		this.animalRepositorio = animalRepositorio;
	}

	@Override
	@Transactional
	public void run(String... args) {
		if (especieRepositorio.count() > 0 || animalRepositorio.count() > 0) {
			return;
		}

		Especie perro = crearEspecie("Perro", "Caninos domésticos de distintos tamaños y edades.");
		Especie gato = crearEspecie("Gato", "Felinos domésticos sociables y en acogida.");
		Especie conejo = crearEspecie("Conejo", "Pequeños mamíferos herbívoros de interior.");
		Especie ave = crearEspecie("Ave", "Aves exóticas o de compañía rescatadas.");
		// Especie sin animales asociados para poder probar un borrado válido frente a uno con conflicto 409.
		crearEspecie("Tortuga", "Quelonios de agua o tierra; actualmente sin ejemplares en el refugio.");

		List<Animal> animales = List.of(
				crearAnimal("Luna", LocalDate.of(2022, 3, 14), SexoAnimal.HEMBRA, EstadoAdopcion.DISPONIBLE, perro),
				crearAnimal("Max", LocalDate.of(2021, 7, 2), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, perro),
				crearAnimal("Kira", LocalDate.of(2023, 1, 19), SexoAnimal.HEMBRA, EstadoAdopcion.RESERVADO, perro),
				crearAnimal("Bruno", LocalDate.of(2019, 11, 5), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, perro),
				crearAnimal("Nala", LocalDate.of(2024, 2, 10), SexoAnimal.HEMBRA, EstadoAdopcion.ADOPTADO, perro),
				crearAnimal("Toby", LocalDate.of(2020, 6, 22), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, perro),
				crearAnimal("Coco", LocalDate.of(2022, 9, 8), SexoAnimal.MACHO, EstadoAdopcion.RESERVADO, perro),
				crearAnimal("Maya", LocalDate.of(2023, 5, 30), SexoAnimal.HEMBRA, EstadoAdopcion.DISPONIBLE, perro),
				crearAnimal("Rocky", LocalDate.of(2018, 12, 1), SexoAnimal.MACHO, EstadoAdopcion.ADOPTADO, perro),
				crearAnimal("Lola", LocalDate.of(2021, 4, 17), SexoAnimal.HEMBRA, EstadoAdopcion.DISPONIBLE, perro),

				crearAnimal("Misi", LocalDate.of(2023, 8, 11), SexoAnimal.HEMBRA, EstadoAdopcion.DISPONIBLE, gato),
				crearAnimal("Simba", LocalDate.of(2022, 1, 25), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, gato),
				crearAnimal("Olivia", LocalDate.of(2024, 4, 3), SexoAnimal.HEMBRA, EstadoAdopcion.RESERVADO, gato),
				crearAnimal("Leo", LocalDate.of(2020, 10, 15), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, gato),
				crearAnimal("Cleo", LocalDate.of(2021, 2, 28), SexoAnimal.HEMBRA, EstadoAdopcion.ADOPTADO, gato),
				crearAnimal("Salem", LocalDate.of(2023, 11, 9), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, gato),
				crearAnimal("Nina", LocalDate.of(2022, 6, 12), SexoAnimal.HEMBRA, EstadoAdopcion.DISPONIBLE, gato),
				crearAnimal("Tom", LocalDate.of(2019, 5, 19), SexoAnimal.MACHO, EstadoAdopcion.RESERVADO, gato),
				crearAnimal("Sombra", LocalDate.of(2024, 1, 7), SexoAnimal.DESCONOCIDO, EstadoAdopcion.DISPONIBLE, gato),

				crearAnimal("Tambor", LocalDate.of(2023, 9, 21), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, conejo),
				crearAnimal("Nube", LocalDate.of(2024, 3, 16), SexoAnimal.HEMBRA, EstadoAdopcion.DISPONIBLE, conejo),
				crearAnimal("Pompon", LocalDate.of(2022, 12, 4), SexoAnimal.MACHO, EstadoAdopcion.RESERVADO, conejo),
				crearAnimal("Canela", LocalDate.of(2023, 7, 29), SexoAnimal.HEMBRA, EstadoAdopcion.ADOPTADO, conejo),
				crearAnimal("Copito", LocalDate.of(2024, 5, 1), SexoAnimal.DESCONOCIDO, EstadoAdopcion.DISPONIBLE, conejo),

				crearAnimal("Kiwi", LocalDate.of(2023, 4, 18), SexoAnimal.DESCONOCIDO, EstadoAdopcion.DISPONIBLE, ave),
				crearAnimal("Paco", LocalDate.of(2021, 8, 27), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, ave),
				crearAnimal("Iris", LocalDate.of(2022, 10, 6), SexoAnimal.HEMBRA, EstadoAdopcion.RESERVADO, ave),
				crearAnimal("Pipo", LocalDate.of(2024, 6, 13), SexoAnimal.MACHO, EstadoAdopcion.DISPONIBLE, ave)
		);

		animalRepositorio.saveAll(animales);
	}

	private Especie crearEspecie(String nombre, String descripcion) {
		Especie especie = new Especie();
		especie.setNombre(nombre);
		especie.setDescripcion(descripcion);
		return especieRepositorio.save(especie);
	}

	private Animal crearAnimal(
			String nombre,
			LocalDate fechaNacimiento,
			SexoAnimal sexo,
			EstadoAdopcion estado,
			Especie especie) {
		Animal animal = new Animal();
		animal.setNombre(nombre);
		animal.setFechaNacimientoAproximada(fechaNacimiento);
		animal.setSexo(sexo);
		animal.setEstadoAdopcion(estado);
		animal.setEspecie(especie);
		return animal;
	}
}
