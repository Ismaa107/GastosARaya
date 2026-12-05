package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.DashboardResponse;
import com.isma.gastosaraya.service.DashboardService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recibe las peticiones del resumen mensual (dashboard).
 */
@RestController
@RequestMapping ("/api/dashboard")
public class DashboardController {

	private final DashboardService dashboardService;

	/**
	 * Crea el controlador con el servicio que Spring inyecta automáticamente.
	 *
	 * @param service lógica del resumen mensual
	 */
	public DashboardController (DashboardService service) {

		this.dashboardService = service;

	}

	/**
	 * Devuelve el resumen de un mes: total, gasto por categoría y estado del presupuesto.
	 * Sin año o sin mes, se usa el mes actual.
	 *
	 * @param anio año (opcional)
	 * @param mes mes de 1 a 12 (opcional)
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return resumen del mes
	 */
	@GetMapping
	public DashboardResponse obtenerDashboard (@RequestParam (required = false) Integer anio,
											   @RequestParam (required = false) Integer mes,
											   @AuthenticationPrincipal Long usuarioId) {

		return dashboardService.obtenerDashboard (anio, mes, usuarioId);

	}

}
