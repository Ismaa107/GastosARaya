package com.isma.gastosaraya.service;

import com.isma.gastosaraya.dto.PresupuestoRequest;
import com.isma.gastosaraya.dto.PresupuestoResponse;
import com.isma.gastosaraya.exception.PeriodoNoValidoException;
import com.isma.gastosaraya.exception.RecursoNoEncontradoException;
import com.isma.gastosaraya.mapper.PresupuestoMapper;
import com.isma.gastosaraya.model.Presupuesto;
import com.isma.gastosaraya.model.Usuario;
import com.isma.gastosaraya.repository.GastoRepository;
import com.isma.gastosaraya.repository.PresupuestoRepository;
import com.isma.gastosaraya.repository.UsuarioRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

// YearMonth: clase de Java que representa un mes de un año (2026-11).
// atDay (1) da el primer día del mes y atEndOfMonth () el último (28, 29, 30 o 31).
// RoundingMode.HALF_UP: redondeo (89.665 pasa a 89.67).
/**
 * Contiene la lógica de negocio del presupuesto mensual: consultarlo, fijarlo,
 * quitarlo, calcular el total gastado en el mes, lo que queda y el porcentaje consumido.
 */
@Service
public class PresupuestoService {

	private static final int ANIO_MINIMO = 2000;
	private static final int ANIO_MAXIMO = 2100;
	private static final BigDecimal CIEN = new BigDecimal ("100");

	private final PresupuestoRepository presupuestoRepository;
	private final GastoRepository gastoRepository;
	private final UsuarioRepository usuarioRepository;
	private final PresupuestoMapper presupuestoMapper;

	/**
	 * Crea el servicio con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param presupuestoRepository acceso a los presupuestos en la base de datos
	 * @param gastoRepository acceso a los gastos en la base de datos
	 * @param usuarioRepository acceso a los usuarios en la base de datos
	 * @param mapper conversor entre entidades y DTOs
	 */
	public PresupuestoService (PresupuestoRepository presupuestoRepository, GastoRepository gastoRepository,
							   UsuarioRepository usuarioRepository, PresupuestoMapper mapper) {

		this.presupuestoRepository = presupuestoRepository;
		this.gastoRepository = gastoRepository;
		this.usuarioRepository = usuarioRepository;
		this.presupuestoMapper = mapper;

	}

	/**
	 * Obtiene el estado del presupuesto de un mes.
	 * Si el mes no tiene presupuesto, la respuesta solo trae el total gastado.
	 *
	 * @param anio año consultado
	 * @param mes mes consultado (de 1 a 12)
	 * @param usuarioId id del usuario
	 * @return estado del presupuesto del mes
	 * @throws PeriodoNoValidoException si el año o el mes están fuera de rango
	 */
	public PresupuestoResponse obtenerPresupuesto (Integer anio, Integer mes, Long usuarioId) {

		comprobarPeriodo (anio, mes);

		Presupuesto presupuesto = presupuestoRepository.findByUsuarioIdAndAnioAndMes (usuarioId, anio, mes).orElse (null);

		return crearRespuesta (anio, mes, presupuesto, usuarioId);

	}

	/**
	 * Fija el presupuesto de un mes: lo crea si no existe o cambia su importe si ya existe.
	 *
	 * @param anio año del presupuesto
	 * @param mes mes del presupuesto (de 1 a 12)
	 * @param request importe del presupuesto
	 * @param usuarioId id del usuario
	 * @return estado del presupuesto del mes
	 * @throws PeriodoNoValidoException si el año o el mes están fuera de rango
	 */
	@Transactional
	public PresupuestoResponse fijarPresupuesto (Integer anio, Integer mes, PresupuestoRequest request, Long usuarioId) {

		comprobarPeriodo (anio, mes);

		Presupuesto presupuesto = presupuestoRepository.findByUsuarioIdAndAnioAndMes (usuarioId, anio, mes).orElse (null);

		if (presupuesto == null) {

			Usuario usuario = buscarUsuario (usuarioId);

			presupuesto = presupuestoMapper.convertirAEntidad (anio, mes, request, usuario);

			presupuestoRepository.save (presupuesto);

		} else {

			presupuesto.setImporte (request.getImporte ());

		}

		return crearRespuesta (anio, mes, presupuesto, usuarioId);

	}

	// delete: borrado físico, hace un DELETE de la fila en la base de datos.
	/**
	 * Quita el presupuesto de un mes borrando su fila de la base de datos.
	 *
	 * @param anio año del presupuesto
	 * @param mes mes del presupuesto (de 1 a 12)
	 * @param usuarioId id del usuario
	 * @throws PeriodoNoValidoException si el año o el mes están fuera de rango
	 * @throws RecursoNoEncontradoException si ese mes no tiene presupuesto
	 */
	@Transactional
	public void quitarPresupuesto (Integer anio, Integer mes, Long usuarioId) {

		comprobarPeriodo (anio, mes);

		Presupuesto presupuesto = presupuestoRepository.findByUsuarioIdAndAnioAndMes (usuarioId, anio, mes).orElse (null);

		if (presupuesto == null) {

			throw new RecursoNoEncontradoException ("No has fijado presupuesto de %d/%d.".formatted (mes, anio));

		}

		presupuestoRepository.delete (presupuesto);

	}

	/**
	 * Crea la respuesta del presupuesto con el total gastado.
	 * Si hay presupuesto, lo que queda (negativo si se ha superado)
	 * y el porcentaje consumido con 2 decimales.
	 *
	 * @param anio año consultado
	 * @param mes mes consultado
	 * @param presupuesto presupuesto del mes o null si no tiene
	 * @param usuarioId id del usuario
	 * @return estado del presupuesto del mes
	 */
	private PresupuestoResponse crearRespuesta (Integer anio, Integer mes, Presupuesto presupuesto, Long usuarioId) {

		BigDecimal totalGastado = calcularTotalGastado (anio, mes, usuarioId);
		PresupuestoResponse response = presupuestoMapper.convertirAResponse (anio, mes, presupuesto, totalGastado);

		if (presupuesto != null) {

			BigDecimal restante = presupuesto.getImporte ().subtract (totalGastado);
			BigDecimal porcentaje = totalGastado.multiply (CIEN).divide (presupuesto.getImporte (), 2, RoundingMode.HALF_UP);

			response.setRestante (restante);
			response.setPorcentaje (porcentaje);

		}

		return response;

	}

	/**
	 * Suma los gastos activos del usuario en un mes, del día 1 al último día.
	 *
	 * @param anio año
	 * @param mes mes (de 1 a 12)
	 * @param usuarioId id del usuario
	 * @return total gastado en el mes, 0 si no hay gastos
	 */
	private BigDecimal calcularTotalGastado (Integer anio, Integer mes, Long usuarioId) {

		YearMonth anioMes = YearMonth.of (anio, mes);
		BigDecimal total = gastoRepository.sumImporteByFechas (usuarioId, anioMes.atDay (1), anioMes.atEndOfMonth ());

		return total != null ? total : BigDecimal.ZERO;

	}

	/**
	 * Comprueba que el año y el mes están dentro del rango permitido.
	 *
	 * @param anio año recibido en la ruta
	 * @param mes mes recibido en la ruta
	 * @throws PeriodoNoValidoException si alguno está fuera de rango
	 */
	private void comprobarPeriodo (Integer anio, Integer mes) {

		if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {

			throw new PeriodoNoValidoException ("El año debe estar entre %d y %d.".formatted (ANIO_MINIMO, ANIO_MAXIMO));

		}

		if (mes < 1 || mes > 12) {

			throw new PeriodoNoValidoException ("El mes debe estar entre 1 y 12.");

		}

	}

	/**
	 * Busca un usuario por su id o lanza una excepción si no existe.
	 *
	 * @param usuarioId id del usuario
	 * @return usuario encontrado
	 * @throws RecursoNoEncontradoException si el usuario no existe
	 */
	private Usuario buscarUsuario (Long usuarioId) {

		Usuario usuario = usuarioRepository.findById (usuarioId).orElse (null);

		if (usuario == null) {

			throw new RecursoNoEncontradoException ("No existe el usuario con el id %d.".formatted (usuarioId));

		}

		return usuario;

	}

}
