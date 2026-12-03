package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.GastoRequest;
import com.isma.gastosaraya.dto.GastoResponse;
import com.isma.gastosaraya.service.GastoService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Recibe las peticiones sobre los gastos: listar, ver, crear, editar y borrar.
 */
@RestController
@RequestMapping ("/api/gastos")
public class GastoController {

	/**
	 * Usuario de prueba de la migración V3. ???Es temporal: en el paso 5.6??? se
	 * sustituye por el usuario que hace la petición (el del token).
	 */
	private static final Long USUARIO_PRUEBA_ID = 1L;

	private final GastoService gastoService;

	/**
	 * Crea el controlador con el servicio que Spring inyecta automáticamente.
	 *
	 * @param service lógica de negocio de los gastos
	 */
	public GastoController (GastoService service) {

		this.gastoService = service;

	}

	/**
	 * Devuelve los gastos del usuario, del más reciente al más antiguo.
	 *
	 * @return lista de gastos
	 */
	@GetMapping
	public List <GastoResponse> listarGastos () {

		return gastoService.listarGastos (USUARIO_PRUEBA_ID);

	}

	// {id}: parte variable de la ruta (GET /api/gastos/3).
	// @PathVariable: copia ese valor de la ruta en el parámetro id.
	/**
	 * Devuelve un gasto del usuario.
	 *
	 * @param id id del gasto
	 * @return datos del gasto
	 */
	@GetMapping ("/{id}")
	public GastoResponse obtenerGasto (@PathVariable Long id) {

		return gastoService.obtenerGasto (id, USUARIO_PRUEBA_ID);

	}

	// @RequestBody: convierte el JSON del cuerpo de la petición en un GastoRequest.
	// @Valid: comprueba las reglas de GastoRequest antes de entrar en el método,
	// si alguna falla, responde 400 sin llegar al servicio.
	// @ResponseStatus (HttpStatus.CREATED): responde 201 en lugar de 200.
	/**
	 * Crea un gasto para el usuario.
	 *
	 * @param request datos del gasto, ya validados
	 * @return gasto creado, con su id
	 */
	@PostMapping
	@ResponseStatus (HttpStatus.CREATED)
	public GastoResponse crearGasto (@Valid @RequestBody GastoRequest request) {

		return gastoService.crearGasto (request, USUARIO_PRUEBA_ID);

	}

	/**
	 * Modifica un gasto del usuario.
	 *
	 * @param id id del gasto
	 * @param request datos nuevos del gasto, ya validados
	 * @return gasto modificado
	 */
	@PutMapping ("/{id}")
	public GastoResponse editarGasto (@PathVariable Long id, @Valid @RequestBody GastoRequest request) {

		return gastoService.editarGasto (id, request, USUARIO_PRUEBA_ID);

	}

	// 204 (No content): el borrado ha ido bien y no hay nada que devolver.
	/**
	 * Borra un gasto del usuario (borrado lógico).
	 *
	 * @param id id del gasto
	 */
	@DeleteMapping ("/{id}")
	@ResponseStatus (HttpStatus.NO_CONTENT)
	public void eliminarGasto (@PathVariable Long id) {

		gastoService.eliminarGasto (id, USUARIO_PRUEBA_ID);

	}

}
