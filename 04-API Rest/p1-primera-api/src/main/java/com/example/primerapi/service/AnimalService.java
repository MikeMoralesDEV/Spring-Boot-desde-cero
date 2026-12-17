package com.example.primerapi.service;

import com.example.primerapi.dto.AnimalPeticion;
import com.example.primerapi.dto.AnimalRespuesta;
import com.example.primerapi.exception.AnimalNoEncontradoException;
import com.example.primerapi.model.Animal;
import com.example.primerapi.repository.AnimalRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnimalService {
    private final AnimalRepository repository;

    public AnimalService(AnimalRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<AnimalRespuesta> listar() {
        return repository.findAll(Sort.by("id")).stream().map(AnimalRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public AnimalRespuesta obtener(long id) {
        return AnimalRespuesta.desde(buscar(id));
    }

    @Transactional
    public AnimalRespuesta crear(AnimalPeticion peticion) {
        Animal animal = new Animal(peticion.nombre().strip(), peticion.especie().strip(), peticion.edad());
        return AnimalRespuesta.desde(repository.save(animal));
    }

    @Transactional
    public AnimalRespuesta actualizar(long id, AnimalPeticion peticion) {
        Animal animal = buscar(id);
        animal.actualizar(peticion.nombre().strip(), peticion.especie().strip(), peticion.edad());
        return AnimalRespuesta.desde(repository.save(animal));
    }

    @Transactional
    public void eliminar(long id) {
        repository.delete(buscar(id));
    }

    private Animal buscar(long id) {
        return repository.findById(id).orElseThrow(() -> new AnimalNoEncontradoException(id));
    }
}
