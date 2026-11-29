package com.isma.gastosaraya.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// @Configuration: clase de configuración que Spring lee al arrancar.
// @Bean: Spring llama al método una vez, guarda el objeto que devuelve y lo entrega
// a quien lo necesite. Aquí lo usa springdoc para la cabecera de la documentación.
/**
 * Configura la información general que muestra la documentación de la API.
 */
@Configuration
public class OpenApiConfig {

	/**
	 * Crea la descripción general de la API: título, descripción y versión.
	 *
	 * @return información de la API para Swagger
	 */
	@Bean
	public OpenAPI crearDocumentacionApi () {

		Info info = new Info ();
		info.setTitle ("Gastos a Raya API");
		info.setDescription ("API REST del gestor de gastos personales Gastos a Raya.");
		info.setVersion ("1.0");

		OpenAPI openAPI = new OpenAPI ();
		openAPI.setInfo (info);

		return openAPI;

	}

}
