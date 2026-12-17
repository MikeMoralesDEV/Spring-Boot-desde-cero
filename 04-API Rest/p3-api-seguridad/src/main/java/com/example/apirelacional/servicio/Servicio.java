package com.example.apirelacional.servicio;

import com.example.apirelacional.dto.Dtos.*;
import com.example.apirelacional.excepcion.ErrorApi.Problema;
import com.example.apirelacional.modelo.Animal;
import com.example.apirelacional.modelo.Especie;
import com.example.apirelacional.repositorio.AnimalRepositorio;
import com.example.apirelacional.repositorio.EspecieRepositorio;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class Servicio {
    private final AnimalRepositorio animales;
    private final EspecieRepositorio especies;

    public Servicio(AnimalRepositorio animales, EspecieRepositorio especies) {
        this.animales = animales;
        this.especies = especies;
    }

    private Especie buscarEspecie(long id) {
        return especies.findById(id).orElseThrow(() -> new Problema(HttpStatus.NOT_FOUND, "Especie no encontrada"));
    }
    private Animal buscarAnimal(long id) {
        return animales.findById(id).orElseThrow(() -> new Problema(HttpStatus.NOT_FOUND, "Animal no encontrado"));
    }
    private EspecieRespuesta especieDto(Especie e) {
        return new EspecieRespuesta(e.getId(), e.getNombre());
    }
    private AnimalRespuesta animalDto(Animal a) {
        return new AnimalRespuesta(a.getId(), a.getNombre(), a.getEdad(), especieDto(a.getEspecie()));
    }

    // Los DTO se construyen dentro de la transacción, antes de cerrar la sesión
    // que permite cargar la especie LAZY. No se entrega la entidad a Jackson.
    @Transactional(readOnly = true)
    public Pagina<EspecieRespuesta> especies(String nombre, Pageable pagina) {
        Page<Especie> resultado = nombre == null ? especies.findAll(pagina)
                : especies.findByNombreContainingIgnoreCase(nombre, pagina);
        return Pagina.desde(resultado.map(this::especieDto));
    }
    @Transactional(readOnly = true)
    public EspecieRespuesta especie(long id) { return especieDto(buscarEspecie(id)); }
    public EspecieRespuesta crearEspecie(EspeciePeticion p) {
        return especieDto(especies.save(new Especie(p.nombre().trim())));
    }
    public EspecieRespuesta actualizarEspecie(long id, EspeciePeticion p) {
        Especie e = buscarEspecie(id);
        e.setNombre(p.nombre().trim());
        return especieDto(e);
    }
    public void eliminarEspecie(long id) {
        Especie e = buscarEspecie(id);
        if (animales.existsByEspecieId(id))
            throw new Problema(HttpStatus.CONFLICT, "La especie está referenciada por animales");
        // La FK también protege frente a escrituras concurrentes; flush hace
        // que la base compruebe la restricción antes de salir del servicio.
        especies.delete(e);
        especies.flush();
    }
    @Transactional(readOnly = true)
    public Pagina<AnimalRespuesta> animales(String nombre, Long especieId, Pageable pagina) {
        Page<Animal> resultado;
        if (nombre != null && especieId != null)
            resultado = animales.findByNombreContainingIgnoreCaseAndEspecieId(nombre, especieId, pagina);
        else if (nombre != null) resultado = animales.findByNombreContainingIgnoreCase(nombre, pagina);
        else if (especieId != null) resultado = animales.findByEspecieId(especieId, pagina);
        else resultado = animales.findAll(pagina);
        return Pagina.desde(resultado.map(this::animalDto));
    }
    @Transactional(readOnly = true)
    public AnimalRespuesta animal(long id) { return animalDto(buscarAnimal(id)); }
    public AnimalRespuesta crearAnimal(AnimalPeticion p) {
        // No aceptamos una especie fabricada en el JSON: buscamos el id real.
        Especie especie = buscarEspecie(p.especieId());
        return animalDto(animales.save(new Animal(p.nombre().trim(), p.edad(), especie)));
    }
    public AnimalRespuesta actualizarAnimal(long id, AnimalPeticion p) {
        Animal animal = buscarAnimal(id);
        Especie especie = buscarEspecie(p.especieId());
        animal.actualizar(p.nombre().trim(), p.edad(), especie);
        return animalDto(animal);
    }
    public void eliminarAnimal(long id) {
        animales.delete(buscarAnimal(id));
    }
}
