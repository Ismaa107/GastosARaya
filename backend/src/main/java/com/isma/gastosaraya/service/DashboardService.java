package com.isma.gastosaraya.service;

import com.isma.gastosaraya.dto.DashboardResponse;
import com.isma.gastosaraya.dto.PresupuestoResponse;
import com.isma.gastosaraya.dto.TotalCategoriaResponse;
import com.isma.gastosaraya.exception.PeriodoNoValidoException;
import com.isma.gastosaraya.repository.GastoRepository;

import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

/**
 * Prepara los datos del resumen de un mes: total gastado, gasto por categoría y estado del presupuesto.
 * Las sumas se hacen en la base de datos.
 */
@Service
public class DashboardService {

	private final GastoRepository gastoRepository;
	private final PresupuestoService presupuestoService;

	/**
	 * Crea el servicio con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param repository acceso a los gastos en la base de datos
	 * @param service lógica del presupuesto mensual
	 */
	public DashboardService (GastoRepository repository, PresupuestoService service) {

		this.gastoRepository = repository;
		this.presupuestoService = service;

	}

	/**
	 * Obtiene el resumen de un mes. Si no se indica el año o el mes, se usa el actual.
	 *
	 * @param anio año consultado o null para el año actual
	 * @param mes mes consultado (de 1 a 12) o null para el mes actual
	 * @param usuarioId id del usuario
	 * @return resumen del mes
	 * @throws PeriodoNoValidoException si el año o el mes están fuera de rango
	 */
	public DashboardResponse obtenerDashboard (Integer anio, Integer mes, Long usuarioId) {

		YearMonth mesActual = YearMonth.now ();
		Integer anioConsultado = anio != null ? anio : mesActual.getYear ();
		Integer mesConsultado = mes != null ? mes : mesActual.getMonthValue ();

		PresupuestoResponse presupuestoResponse = presupuestoService.obtenerPresupuesto (anioConsultado, mesConsultado, usuarioId);

		YearMonth anioMes = YearMonth.of (anioConsultado, mesConsultado);
		List <TotalCategoriaResponse> listaTotales = gastoRepository.sumImporteGroupByCategoria (usuarioId, anioMes.atDay (1), anioMes.atEndOfMonth ());

		DashboardResponse dashboardResponse = new DashboardResponse ();
		dashboardResponse.setAnio (anioConsultado);
		dashboardResponse.setMes (mesConsultado);
		dashboardResponse.setTotalMes (presupuestoResponse.getTotalGastado ());
		dashboardResponse.setTotalesPorCategoria (listaTotales);
		dashboardResponse.setPresupuesto (presupuestoResponse);

		return dashboardResponse;

	}

}
