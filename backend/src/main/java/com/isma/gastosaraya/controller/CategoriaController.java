package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.CategoriaResponse;
import com.isma.gastosaraya.service.CategoriaService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// @RestController: clase que recibe peticiones HTTP.
// Lo que devuelven sus métodos se convierte a JSON automáticamente (con Jackson).
// @RequestMapping: parte común de la ruta de todos los endpoints de la clase.
/**
 * Recibe las peticiones sobre las categorías fijas.
 */
@RestController
@RequestMapping ("/api/categorias")
public class CategoriaController {

	private final CategoriaService categoriaService;

	/**
	 * Crea el controlador con el servicio que Spring inyecta automáticamente.
	 *
	 * @param service lógica de negocio de las categorías
	 */
	public CategoriaController (CategoriaService service) {

		this.categoriaService = service;

	}

	// @GetMapping: este método responde a GET /api/categorias.
	// Si no se indica otro código, la respuesta es 200 (OK).
	/**
	 * Devuelve todas las categorías en su orden de aparición.
	 *
	 * @return lista de categorías
	 */
	@GetMapping
	public List <CategoriaResponse> listarCategorias () {

		return categoriaService.listarCategorias ();

	}

}
