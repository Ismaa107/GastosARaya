package com.isma.gastosaraya.mapper;

import com.isma.gastosaraya.dto.CategoriaResponse;
import com.isma.gastosaraya.model.Categoria;

import org.springframework.stereotype.Component;

// @Component: Spring crea una única instancia de esta clase y la inyecta donde se
// necesite (en los servicios).
// @Service y @Controller son variantes de @Component.
/**
 * Convierte la entidad Categoria en su DTO de respuesta (mapeo manual).
 */
@Component
public class CategoriaMapper {

	/**
	 * Convierte una categoría en el DTO que se devuelve al cliente.
	 *
	 * @param categoria categoría leída de la base de datos
	 * @return datos de la categoría para la respuesta
	 */
	public CategoriaResponse convertirAResponse (Categoria categoria) {

		CategoriaResponse response = new CategoriaResponse ();
		response.setId (categoria.getId ());
		response.setNombre (categoria.getNombre ());

		return response;

	}

}
