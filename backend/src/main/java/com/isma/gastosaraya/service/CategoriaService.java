package com.isma.gastosaraya.service;

import com.isma.gastosaraya.dto.CategoriaResponse;
import com.isma.gastosaraya.mapper.CategoriaMapper;
import com.isma.gastosaraya.model.Categoria;
import com.isma.gastosaraya.repository.CategoriaRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// @Service: indica a Spring que esta clase contiene lógica de negocio.
// Spring crea una única instancia y la inyecta donde se necesite.
/**
 * Contiene la lógica de negocio de las categorías fijas.
 */
@Service
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;
	private final CategoriaMapper categoriaMapper;

	// Inyección por constructor: al crear el servicio, Spring le pasa el repositorio
	// y el mapper que ya ha creado. Con un solo constructor no hace falta @Autowired.
	/**
	 * Crea el servicio con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param repository acceso a las categorías en la base de datos
	 * @param mapper conversor de entidades a DTOs
	 */
	public CategoriaService (CategoriaRepository repository, CategoriaMapper mapper) {

		this.categoriaRepository = repository;
		this.categoriaMapper = mapper;

	}

	/**
	 * Obtiene todas las categorías en su orden de aparición (con "Otros" al final).
	 *
	 * @return lista de categorías en formato de respuesta
	 */
	public List <CategoriaResponse> listarCategorias () {

		List <Categoria> listaCategorias = categoriaRepository.findAllByOrderByIdAsc ();
		List <CategoriaResponse> listaRespuestas = new ArrayList <> ();

		for (Categoria c : listaCategorias) {

			listaRespuestas.add (categoriaMapper.convertirAResponse (c));

		}

		return listaRespuestas;

	}

}
