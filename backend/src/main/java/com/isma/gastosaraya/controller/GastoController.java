package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.GastoRequest;
import com.isma.gastosaraya.dto.GastoResponse;
import com.isma.gastosaraya.service.GastoService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

// @AuthenticationPrincipal: Spring copia en el parámetro el usuario
// que JwtAuthFilter guardó para esta petición, que es su id.
// El usuario sale siempre del token, nunca de la ruta ni del JSON:
// nadie puede pedir los gastos de otro cambiando un número.
/**
 * Recibe las peticiones sobre los gastos: listar, ver, crear, editar y borrar.
 */
@RestController
@RequestMapping ("/api/gastos")
public class GastoController {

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
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return lista de gastos
	 */
	@GetMapping
	public List <GastoResponse> listarGastos (@AuthenticationPrincipal Long usuarioId) {

		return gastoService.listarGastos (usuarioId);

	}

	// {id}: parte variable de la ruta (GET /api/gastos/3).
	// @PathVariable: copia ese valor de la ruta en el parámetro id.
	/**
	 * Devuelve un gasto del usuario.
	 *
	 * @param id id del gasto
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return datos del gasto
	 */
	@GetMapping ("/{id}")
	public GastoResponse obtenerGasto (@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {

		return gastoService.obtenerGasto (id, usuarioId);

	}

	// @RequestBody: convierte el JSON del cuerpo de la petición en un GastoRequest.
	// @Valid: comprueba las reglas de GastoRequest antes de entrar en el método,
	// si alguna falla, responde 400 sin llegar al servicio.
	// @ResponseStatus (HttpStatus.CREATED): responde 201 en lugar de 200.
	/**
	 * Crea un gasto para el usuario.
	 *
	 * @param request datos del gasto, ya validados
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return gasto creado, con su id
	 */
	@PostMapping
	@ResponseStatus (HttpStatus.CREATED)
	public GastoResponse crearGasto (@Valid @RequestBody GastoRequest request, @AuthenticationPrincipal Long usuarioId) {

		return gastoService.crearGasto (request, usuarioId);

	}

	/**
	 * Modifica un gasto del usuario.
	 *
	 * @param id id del gasto
	 * @param request datos nuevos del gasto, ya validados
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return gasto modificado
	 */
	@PutMapping ("/{id}")
	public GastoResponse editarGasto (@PathVariable Long id, @Valid @RequestBody GastoRequest request, @AuthenticationPrincipal Long usuarioId) {

		return gastoService.editarGasto (id, request, usuarioId);

	}

	// 204 (No content): el borrado ha ido bien y no hay nada que devolver.
	/**
	 * Borra un gasto del usuario (borrado lógico).
	 *
	 * @param id id del gasto
	 * @param usuarioId id del usuario que hace la petición (del token)
	 */
	@DeleteMapping ("/{id}")
	@ResponseStatus (HttpStatus.NO_CONTENT)
	public void eliminarGasto (@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {

		gastoService.eliminarGasto (id, usuarioId);

	}

}
