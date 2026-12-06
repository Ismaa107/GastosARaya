package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.GastoRequest;
import com.isma.gastosaraya.dto.GastoResponse;
import com.isma.gastosaraya.service.GastoService;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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

	// @RequestParam: copia en el parámetro un valor de la URL (GET /api/gastos?categoriaId=5&texto=compra).
	// required = false: el valor es opcional si no viene en la URL, el parámetro vale null.
	// @DateTimeFormat (iso = DateTimeFormat.ISO.DATE): la fecha llega con el formato yyyy-MM-dd (2000-01-01).
	/**
	 * Devuelve los gastos del usuario que cumplen los filtros, del más reciente al más antiguo.
	 * Todos los filtros son opcionales y se pueden combinar.
	 *
	 * @param fechaDesde fecha mínima con el formato yyyy-MM-dd
	 * @param fechaHasta fecha máxima con el formato yyyy-MM-dd
	 * @param categoriaId id de la categoría
	 * @param texto texto que se busca en el nombre y la descripción, sin distinguir mayúsculas
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return lista de gastos
	 */
	@GetMapping
	public List <GastoResponse> listarGastos (@RequestParam (required = false) @DateTimeFormat (iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
											  @RequestParam (required = false) @DateTimeFormat (iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
											  @RequestParam (required = false) Long categoriaId,
											  @RequestParam (required = false) String texto,
											  @AuthenticationPrincipal Long usuarioId) {

		return gastoService.listarGastos (fechaDesde, fechaHasta, categoriaId, texto, usuarioId);

	}

	// ResponseEntity: respuesta completa (cuerpo, cabeceras y código). Aquí hace falta para añadir cabeceras.
	// Content-Disposition "attachment": el navegador descarga la respuesta como archivo con ese nombre.
	/**
	 * Descarga todos los gastos activos del usuario en un archivo CSV.
	 *
	 * @param usuarioId id del usuario que hace la petición (del token)
	 * @return archivo gastos.csv
	 */
	@GetMapping ("/exportar/csv")
	public ResponseEntity <byte []> exportarGastosCsv (@AuthenticationPrincipal Long usuarioId) {

		byte [] contenido = gastoService.exportarGastosCsv (usuarioId);

		HttpHeaders cabeceras = new HttpHeaders ();
		cabeceras.setContentType (new MediaType ("text", "csv", StandardCharsets.UTF_8));
		cabeceras.set (HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"gastos.csv\"");

		return new ResponseEntity <> (contenido, cabeceras, HttpStatus.OK);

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
