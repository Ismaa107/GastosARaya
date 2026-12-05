package com.isma.gastosaraya.repository;

import com.isma.gastosaraya.model.Gasto;
import com.isma.gastosaraya.dto.TotalCategoriaResponse;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a los gastos en la base de datos.
 * Todas las consultas filtran por usuario y descartan los gastos eliminados (borrado lógico).
 */
public interface GastoRepository extends JpaRepository <Gasto, Long> {

	// @Query: consulta escrita a mano en JPQL, el lenguaje de consultas de JPA.
	// Similar a SQL, usa las clases y sus atributos (Gasto, g.categoria.id), no las tablas.
	// :usuarioId, :fechaDesde, etc: parámetros con nombre. Spring les da el valor del parámetro del método que se llama igual.
	// :fechaDesde IS NULL OR: si el filtro llega a null, la condición se cumple siempre y el filtro no se aplica.
	// CAST (:fechaDesde AS LocalDate): indica a PostgreSQL que el parámetro es una fecha,
	// sin eso "? IS NULL" no sabe de qué tipo es y falla.
	// LIKE compara con un patrón. % significa "cualquier texto" ('%compra%' = contiene "compra").
	/**
	 * Obtiene los gastos activos de un usuario que cumplen los filtros, del más reciente al más antiguo.
	 * Los filtros que llegan a null no se aplican.
	 *
	 * @param usuarioId id del usuario
	 * @param fechaDesde fecha mínima o null
	 * @param fechaHasta fecha máxima o null
	 * @param categoriaId id de la categoría o null
	 * @param patron texto buscado en minúsculas y entre % ("%compra%") o null
	 * @return lista de gastos que cumplen los filtros
	 */
	@Query ("""
			SELECT g FROM Gasto g
			WHERE g.usuario.id = :usuarioId
			AND g.eliminado = false
			AND (CAST (:fechaDesde AS LocalDate) IS NULL OR g.fecha >= :fechaDesde)
			AND (CAST (:fechaHasta AS LocalDate) IS NULL OR g.fecha <= :fechaHasta)
			AND (:categoriaId IS NULL OR g.categoria.id = :categoriaId)
			AND (:patron IS NULL OR LOWER (g.nombre) LIKE :patron OR LOWER (g.descripcion) LIKE :patron)
			ORDER BY g.fecha DESC, g.id DESC""")
	List <Gasto> findByFiltros (Long usuarioId, LocalDate fechaDesde, LocalDate fechaHasta, Long categoriaId, String patron);

	// SUM: suma los importes en la propia base de datos y devuelve un solo número.
	// Si no hay ningún gasto en esas fechas, SUM devuelve null: el servicio lo convierte en 0.
	/**
	 * Suma los importes de los gastos activos de un usuario entre dos fechas (incluidas).
	 *
	 * @param usuarioId id del usuario
	 * @param fechaInicio primer día del periodo
	 * @param fechaFin último día del periodo
	 * @return suma de los importes, o null si no hay gastos en el periodo
	 */
	@Query ("""
			SELECT SUM (g.importe) FROM Gasto g
			WHERE g.usuario.id = :usuarioId
			AND g.eliminado = false
			AND g.fecha BETWEEN :fechaInicio AND :fechaFin""")
	BigDecimal sumImporteByFechas (Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin);

	// GROUP BY: agrupa los gastos por categoría y SUM suma los importes de cada grupo.
	// SELECT new: crea un TotalCategoriaResponse por cada grupo con su constructor (hay que escribir el paquete completo).
	/**
	 * Suma los gastos activos de un usuario entre dos fechas, agrupados por categoría
	 * y ordenados de más gasto a menos. Las categorías sin gastos no aparecen.
	 *
	 * @param usuarioId id del usuario
	 * @param fechaInicio primer día del periodo
	 * @param fechaFin último día del periodo
	 * @return total de cada categoría con gastos en el periodo
	 */
	@Query ("""
			SELECT new com.isma.gastosaraya.dto.TotalCategoriaResponse (g.categoria.id, g.categoria.nombre, SUM (g.importe))
			FROM Gasto g
			WHERE g.usuario.id = :usuarioId
			AND g.eliminado = false
			AND g.fecha BETWEEN :fechaInicio AND :fechaFin
			GROUP BY g.categoria.id, g.categoria.nombre
			ORDER BY SUM (g.importe) DESC""")
	List <TotalCategoriaResponse> sumImporteGroupByCategoria (Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin);

	// Optional: un contenedor que puede tener un gasto o estar vacío.
	// En el servicio se usa .orElse (null) y una cláusula de guarda (comprobación al inicio
	// de un método que corta su ejecución con una excepción si no se cumple una condición).
	/**
	 * Busca un gasto activo que pertenezca al usuario indicado.
	 *
	 * @param id id del gasto
	 * @param usuarioId id del usuario propietario del gasto
	 * @return gasto o vacío si no existe, está eliminado o es de otro usuario
	 */
	Optional <Gasto> findByIdAndUsuarioIdAndEliminadoFalse (Long id, Long usuarioId);

}
