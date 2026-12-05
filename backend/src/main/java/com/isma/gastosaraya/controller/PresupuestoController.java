package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.PresupuestoRequest;
import com.isma.gastosaraya.dto.PresupuestoResponse;
import com.isma.gastosaraya.service.PresupuestoService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recibe las peticiones sobre el presupuesto mensual: consultarlo, fijarlo y quitarlo.
 * PUT se usa para fijar porque hay máximo un presupuesto por mes: lo crea o lo sustituye.
 */
@RestController
@RequestMapping ("/api/presupuestos")
public class PresupuestoController {

	private final PresupuestoService presupuestoService;

	/**
	 * Crea el controlador con el servicio que Spring inyecta automáticamente.
	 *
	 * @param service lógica de negocio del presupuesto
	 */
	public PresupuestoController (PresupuestoService service) {

		this.presupuestoService = service;

	}

	/**
	 * Devuelve el estado del presupuesto de un mes (200 aunque el mes no tenga presupuesto).
	 *
	 * @param anio año (por ejemplo, 2026)
	 * @param mes mes de 1 a 12
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return estado del presupuesto del mes
	 */
	@GetMapping ("/{anio}/{mes}")
	public PresupuestoResponse obtenerPresupuesto (@PathVariable Integer anio, @PathVariable Integer mes,
												   @AuthenticationPrincipal Long usuarioId) {

		return presupuestoService.obtenerPresupuesto (anio, mes, usuarioId);

	}

	/**
	 * Fija el presupuesto de un mes (lo crea o cambia su importe).
	 *
	 * @param anio año (por ejemplo, 2026)
	 * @param mes mes de 1 a 12
	 * @param request importe del presupuesto validado
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return estado del presupuesto del mes
	 */
	@PutMapping ("/{anio}/{mes}")
	public PresupuestoResponse fijarPresupuesto (@PathVariable Integer anio, @PathVariable Integer mes,
												 @Valid @RequestBody PresupuestoRequest request,
												 @AuthenticationPrincipal Long usuarioId) {

		return presupuestoService.fijarPresupuesto (anio, mes, request, usuarioId);

	}

	/**
	 * Quita el presupuesto de un mes (borrado físico).
	 *
	 * @param anio año (por ejemplo, 2026)
	 * @param mes mes de 1 a 12
	 * @param usuarioId id del usuario que hace la petición (del token)
	 */
	@DeleteMapping ("/{anio}/{mes}")
	@ResponseStatus (HttpStatus.NO_CONTENT)
	public void quitarPresupuesto (@PathVariable Integer anio, @PathVariable Integer mes,
								   @AuthenticationPrincipal Long usuarioId) {

		presupuestoService.quitarPresupuesto (anio, mes, usuarioId);

	}

}
