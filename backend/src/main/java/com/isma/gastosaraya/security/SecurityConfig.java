package com.isma.gastosaraya.security;

import com.isma.gastosaraya.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

// SecurityFilterChain: lista de reglas que Spring Security aplica a cada petición
// (qué rutas son públicas y cuáles piden autenticación).
// Al declararla con @Bean sustituye a la configuración por defecto.
/**
 * Configuración de seguridad de la API: sin estado, con token JWT, CORS para React y errores 401 con el formato común.
 */
@Configuration
public class SecurityConfig {

	private final JwtService jwtService;
	private final UsuarioRepository usuarioRepository;
	private final HandlerExceptionResolver manejadorExcepciones;
	private final String origenFrontend;

	// HandlerExceptionResolver: pieza de Spring que lleva una excepción hasta GlobalExceptionHandler.
	// @Qualifier ("handlerExceptionResolver") elige la implementación que conoce los @RestControllerAdvice.
	/**
	 * Crea la configuración con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param service creación y comprobación de los tokens JWT
	 * @param repository acceso a los usuarios en la base de datos
	 * @param resolver lleva los errores de seguridad a GlobalExceptionHandler
	 * @param origen dirección de React autorizada por CORS (propiedad cors.origen)
	 */
	public SecurityConfig (JwtService service, UsuarioRepository repository,
						   @Qualifier ("handlerExceptionResolver") HandlerExceptionResolver resolver,
						   @Value ("${cors.origen}") String origen) {

		this.jwtService = service;
		this.usuarioRepository = repository;
		this.manejadorExcepciones = resolver;
		this.origenFrontend = origen;

	}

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
	// authenticationEntryPoint: qué se responde a una petición sin autenticar,
	// aquí se pasa el error a GlobalExceptionHandler, que responde 401 con ErrorResponse.
	// addFilterBefore: coloca el filtro JWT antes del filtro de login de Spring, al principio de la cadena.
	/**
	 * Define las reglas de seguridad: sin estado, sin CSRF, con CORS, registro, login y Swagger públicos,
	 * el resto de la API con token y 401 con el formato común si no lo hay.
	 *
	 * @param http configurador de seguridad que proporciona Spring
	 * @return cadena de filtros de seguridad
	 * @throws Exception si la configuración no es válida
	 */
	@Bean
	public SecurityFilterChain configurarSeguridad (HttpSecurity http) throws Exception {

		JwtAuthFilter filtroJwt = new JwtAuthFilter (jwtService, usuarioRepository);

		// Spring Security solo se configura con lambdas.
		http.csrf (csrf -> csrf.disable ());
		http.cors (cors -> cors.configurationSource (crearConfiguracionCors ()));
		http.sessionManagement (sesion -> sesion.sessionCreationPolicy (SessionCreationPolicy.STATELESS));
		http.authorizeHttpRequests (reglas -> reglas
			.requestMatchers ("/api/auth/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
			.permitAll ().anyRequest ().authenticated ());
		http.exceptionHandling (errores -> errores
			.authenticationEntryPoint ((request, response, e) -> manejadorExcepciones
				.resolveException (request, response, null, e)));
		http.addFilterBefore (filtroJwt, UsernamePasswordAuthenticationFilter.class);

		return http.build ();

	}

	// CORS: el navegador solo deja que una web llame a otra dirección
	// (React en el 5173 al backend en el 8080) si el servidor lo permite.
	// Postman no lo necesita porque no es un navegador.
	/**
	 * Permite que React, desde su dirección, llame a la API con el token.
	 *
	 * @return reglas de CORS para las rutas /api/**
	 */
	private CorsConfigurationSource crearConfiguracionCors () {

		CorsConfiguration configuration = new CorsConfiguration ();
		configuration.setAllowedOrigins (List.of (origenFrontend));
		configuration.setAllowedMethods (List.of ("GET", "POST", "PUT", "DELETE"));
		configuration.setAllowedHeaders (List.of ("Authorization", "Content-Type"));

		UrlBasedCorsConfigurationSource origenConfiguracion = new UrlBasedCorsConfigurationSource ();
		origenConfiguracion.registerCorsConfiguration ("/api/**", configuration);

		return origenConfiguracion;

	}

}
