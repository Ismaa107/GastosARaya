package com.isma.gastosaraya.model;

/**
 * Estado del presupuesto de un mes según lo gastado: normal, aviso (al 80 %) o superado (más del 100 %).
 * No se guarda en la base de datos: se calcula en cada consulta.
 */
public enum EstadoPresupuesto {

	NORMAL ("Normal"),
	AVISO ("Aviso"),
	SUPERADO ("Superado");

	private final String nombre;

	/**
	 * Crea un estado del presupuesto con su texto visible.
	 *
	 * @param nombre texto que se muestra al usuario
	 */
	EstadoPresupuesto (String nombre) {

		this.nombre = nombre;

	}

	/**
	 * Devuelve el texto visible del estado.
	 *
	 * @return nombre del estado para mostrar
	 */
	public String getNombre () {

		return nombre;

	}

}
