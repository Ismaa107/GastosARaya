package com.isma.gastosaraya.repository;

import com.isma.gastosaraya.model.Presupuesto;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a los presupuestos mensuales en la base de datos.
 */
public interface PresupuestoRepository extends JpaRepository <Presupuesto, Long> {

	/**
	 * Busca el presupuesto de un usuario para un año y un mes.
	 *
	 * @param usuarioId id del usuario
	 * @param anio año del presupuesto
	 * @param mes mes del presupuesto (de 1 a 12)
	 * @return presupuesto o vacío si ese mes no tiene
	 */
	Optional <Presupuesto> findByUsuarioIdAndAnioAndMes (Long usuarioId, Integer anio, Integer mes);

}
