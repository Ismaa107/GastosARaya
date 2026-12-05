package com.isma.gastosaraya.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Total gastado en una categoría durante un mes (una porción del gráfico del dashboard).
 */
@Getter
@Setter
@NoArgsConstructor
public class TotalCategoriaResponse {

	private Long categoriaId;
	private String categoriaNombre;
	private BigDecimal total;

	// Constructor que usa la consulta JPQL "SELECT new ...": crea un objeto por cada fila del resultado.
	// Los parámetros tienen que ir en el mismo orden y con los mismos tipos que en el SELECT.
	/**
	 * Crea el total de una categoría con los datos de una fila de la consulta.
	 *
	 * @param categoriaId id de la categoría
	 * @param categoriaNombre nombre de la categoría
	 * @param total suma de los importes de la categoría en el mes
	 */
	public TotalCategoriaResponse (Long categoriaId, String categoriaNombre, BigDecimal total) {

		this.categoriaId = categoriaId;
		this.categoriaNombre = categoriaNombre;
		this.total = total;
	}

}
