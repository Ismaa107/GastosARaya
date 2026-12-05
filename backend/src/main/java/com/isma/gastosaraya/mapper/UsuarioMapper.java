package com.isma.gastosaraya.mapper;

import com.isma.gastosaraya.dto.LoginResponse;
import com.isma.gastosaraya.dto.RegistroRequest;
import com.isma.gastosaraya.dto.UsuarioResponse;
import com.isma.gastosaraya.model.Usuario;

import org.springframework.stereotype.Component;

/**
 * Convierte entre la entidad Usuario y sus DTOs.
 */
@Component
public class UsuarioMapper {

	/**
	 * Crea un usuario nuevo con los datos del registro.
	 *
	 * @param request datos recibidos de React
	 * @param email email ya preparado por el servicio (sin espacios y en minúsculas)
	 * @param hashContrasena hash de BCrypt de la contraseña
	 * @return usuario sin id, listo para guardar
	 */
	public Usuario convertirAEntidad (RegistroRequest request, String email, String hashContrasena) {

		Usuario usuario = new Usuario ();
		usuario.setNombre (request.getNombre ().trim ());
		usuario.setEmail (email);
		usuario.setContrasena (hashContrasena);

		return usuario;

	}

	/**
	 * Convierte un usuario en la respuesta de la API, sin la contraseña.
	 *
	 * @param usuario usuario guardado
	 * @return datos públicos del usuario
	 */
	public UsuarioResponse convertirAResponse (Usuario usuario) {

		UsuarioResponse response = new UsuarioResponse ();
		response.setId (usuario.getId ());
		response.setNombre (usuario.getNombre ());
		response.setEmail (usuario.getEmail ());

		return response;

	}

	/**
	 * Prepara la respuesta de un inicio de sesión correcto.
	 *
	 * @param usuario usuario que ha iniciado sesión
	 * @param token token JWT generado para él
	 * @return token y nombre del usuario
	 */
	public LoginResponse convertirALoginResponse (Usuario usuario, String token) {

		LoginResponse response = new LoginResponse ();
		response.setToken (token);
		response.setNombre (usuario.getNombre ());

		return response;

	}

}
