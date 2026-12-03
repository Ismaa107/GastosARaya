package com.isma.gastosaraya.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

// SecurityFilterChain: lista de reglas que Spring Security aplica a cada petición
// (qué rutas son públicas y cuáles piden autenticación).
// Al declararla con @Bean sustituye a la configuración por defecto.
/**
 * Configuración de seguridad de la API.???Se completa en el paso 5.5 con el filtro JWT y CORS.???
 */
@Configuration
public class SecurityConfig {

	// PasswordEncoder: interfaz de Spring para guardar y comprobar contraseñas.
	// BCryptPasswordEncoder genera hashes $2a$10$, el mismo formato que el usuario de prueba de la V3.
	/**
	 * Crea el codificador de contraseñas con BCrypt que usan el registro y el login.
	 *
	 * @return codificador de contraseñas
	 */
	@Bean
	public PasswordEncoder crearCodificadorContrasenas () {

		return new BCryptPasswordEncoder ();

	}

	// CSRF: protección para webs con sesión guardada en cookies.
	// Esta API no usa cookies (el token viaja en una cabecera), así que se desactiva.
	// STATELESS: Spring no crea sesiones en el servidor.
	// HttpStatusEntryPoint: sin login de Spring, una petición sin autenticar daría 403; así da 401.
	/**
	 * Define las reglas de seguridad: sin estado, sin CSRF, registro, login y Swagger públicos,
	 * el resto de la API con autenticación y 401 si no la hay.
	 *
	 * @param http configurador de seguridad que proporciona Spring
	 * @return cadena de filtros de seguridad
	 * @throws Exception si la configuración no es válida
	 */
	@Bean
	public SecurityFilterChain configurarSeguridad (HttpSecurity http) throws Exception {

		// Spring Security solo se configura con lambdas.
		http.csrf (csrf -> csrf.disable ());
		http.sessionManagement (sesion -> sesion.sessionCreationPolicy (SessionCreationPolicy.STATELESS));
		http.authorizeHttpRequests (reglas -> reglas
			.requestMatchers ("/api/auth/**", "/swagger-ui.html", "/swagger-ui.**", "/v3/api-docs/**")
			.permitAll ().anyRequest ().authenticated ());
		http.exceptionHandling (errores -> errores.authenticationEntryPoint (new HttpStatusEntryPoint (HttpStatus.UNAUTHORIZED)));

		return http.build ();

	}

}
