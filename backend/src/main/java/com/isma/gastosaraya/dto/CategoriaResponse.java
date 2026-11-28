package com.isma.gastosaraya.dto;

// DTO de respuesta: Spring lo convierte a JSON con la librería Jackson, que usa los getters.
// Ejemplo: {"id": 1, "nombre": "Alimentación"}.

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos de una categoría que se devuelven al cliente.
 */
@Getter
@Setter
@NoArgsConstructor
public class CategoriaResponse {

	private Long id;
	private String nombre;

}
