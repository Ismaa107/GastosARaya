package com.isma.gastosaraya.security;

// OncePerRequestFilter: filtro de Spring que se ejecuta una vez en cada petición, antes de que
// llegue al controlador. Es el "portero" del flujo JWT.
// SecurityContextHolder: sitio donde Spring Security guarda quién hace la petición actual. Si el
// filtro no guarda a nadie, la petición es anónima y las rutas protegidas responden 401.

import com.isma.gastosaraya.model.Usuario;
import com.isma.gastosaraya.repository.UsuarioRepository;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lee el token JWT de la cabecera Authorization, si es válido, identifica al usuario que hace la petición.
 * No lleva @Component: lo crea SecurityConfig, para que Spring no lo registre dos veces.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

	private static final String PREFIJO_BEARER = "Bearer ";
	private static final Logger LOG = LoggerFactory.getLogger (JwtAuthFilter.class);

	private final JwtService jwtService;
	private final UsuarioRepository usuarioRepository;

	/**
	 * Crea el filtro con lo que necesita para comprobar el token y buscar al usuario.
	 *
	 * @param service creación y comprobación de los tokens JWT
	 * @param repository acceso a los usuarios en la base de datos
	 */
	public JwtAuthFilter (JwtService service, UsuarioRepository repository) {

		this.jwtService = service;
		this.usuarioRepository = repository;

	}

	// UsernamePasswordAuthenticationToken: objeto de Spring Security que representa a un usuario ya autenticado.
	// Lleva el id del usuario, sin contraseña (null) y sin roles (lista vacía).
	/**
	 * Si la petición trae "Authorization: Bearer <token>" con un token válido,
	 * guarda el id del usuario como usuario de la petición.
	 * Si no, la deja pasar sin usuario: las rutas protegidas responderán 401.
	 *
	 * @param request petición recibida
	 * @param response respuesta que se enviará
	 * @param cadenaFiltros resto de filtros, hasta llegar al controlador
	 * @throws ServletException si falla otro filtro de la cadena
	 * @throws IOException si falla la lectura o la escritura de la petición
	 */
	@Override
	protected void doFilterInternal (HttpServletRequest request, HttpServletResponse response, FilterChain cadenaFiltros) throws ServletException, IOException {

		String cabecera = request.getHeader ("Authorization");

		if (cabecera != null && cabecera.startsWith (PREFIJO_BEARER)) {

			String token = cabecera.substring (PREFIJO_BEARER.length ());
			Usuario usuario = buscarUsuarioDelToken (token);

			if (usuario != null) {

				UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken (usuario.getId (), null, List.of ());
				SecurityContextHolder.getContext ().setAuthentication (autenticacion);

			}

		}

		cadenaFiltros.doFilter (request, response);

	}

	/**
	 * Comprueba el token y busca al usuario de su email.
	 *
	 * @param token token recibido, sin el prefijo "Bearer "
	 * @return usuario, null si el token no es válido, ha caducado o su usuario ya no existe
	 */
	private Usuario buscarUsuarioDelToken (String token) {

		Usuario usuario = null;

		try {

			String email = jwtService.obtenerEmail (token);
			usuario = usuarioRepository.findByEmail (email).orElse (null);

		} catch (JwtException | IllegalArgumentException e) {

			LOG.debug ("Token JWT no váilido: {}", e.getMessage ());

		}

		return usuario;

	}

}
