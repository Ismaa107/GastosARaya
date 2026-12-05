package com.isma.gastosaraya.service;

import com.isma.gastosaraya.dto.LoginRequest;
import com.isma.gastosaraya.dto.LoginResponse;
import com.isma.gastosaraya.dto.RegistroRequest;
import com.isma.gastosaraya.dto.UsuarioResponse;
import com.isma.gastosaraya.exception.CredencialesIncorrectasException;
import com.isma.gastosaraya.exception.EmailDuplicadoException;
import com.isma.gastosaraya.mapper.UsuarioMapper;
import com.isma.gastosaraya.model.Usuario;
import com.isma.gastosaraya.repository.UsuarioRepository;
import com.isma.gastosaraya.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Contiene la lógica de registro e inicio de sesión.
 */
@Service
public class AuthService {

	private final UsuarioRepository usuarioRepository;
	private final UsuarioMapper usuarioMapper;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	/**
	 * Crea el servicio con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param repository acceso a los usuarios en la base de datos
	 * @param mapper conversor entre la entidad Usuario y sus DTOs
	 * @param encoder codificador de contraseñas (BCrypt)
	 * @param service creación de los tokens JWT
	 */
	public AuthService (UsuarioRepository repository, UsuarioMapper mapper, PasswordEncoder encoder, JwtService service) {

		this.usuarioRepository = repository;
		this.usuarioMapper = mapper;
		this.passwordEncoder = encoder;
		this.jwtService = service;

	}

	/**
	 * Registra un usuario nuevo con el email en minúsculas y la contraseña como hash de BCrypt.
	 *
	 * @param request datos del registro
	 * @return datos públicos del usuario creado
	 * @throws EmailDuplicadoException si el email ya tiene una cuenta
	 */
	@Transactional
	public UsuarioResponse registrar (RegistroRequest request) {

		String email = normalizarEmail (request.getEmail ());

		if (usuarioRepository.existsByEmail (email)) {

			throw new EmailDuplicadoException ("Ya existe una cuenta con ese email.");

		}

		String hashContrasena = passwordEncoder.encode (request.getContrasena ());
		Usuario usuario = usuarioMapper.convertirAEntidad (request, email, hashContrasena);
		Usuario usuarioGuardado = usuarioRepository.save (usuario);

		return usuarioMapper.convertirAResponse (usuarioGuardado);

	}

	/**
	 * Comprueba el email y la contraseña, si son correctos, genera el token del usuario.
	 * Si el email no existe o la contraseña no coincide, el error es el mismo,
	 * para no revelar qué emails tienen cuenta.
	 *
	 * @param request email y contraseña recibidos
	 * @return nombre y token del usuario
	 * @throws CredencialesIncorrectasException si el email o la contraseña no son correctos
	 */
	public LoginResponse iniciarSesion (LoginRequest request) {

		String email = normalizarEmail (request.getEmail ());
		Usuario usuario = usuarioRepository.findByEmail (email).orElse (null);

		if (usuario == null || !passwordEncoder.matches (request.getContrasena (), usuario.getContrasena ())) {

			throw new CredencialesIncorrectasException ("El email o la contraseña no son correctos.");

		}

		String token = jwtService.generarToken (usuario.getEmail ());

		return usuarioMapper.convertirALoginResponse (usuario, token);

	}

	/**
	 * Prepara un email para guardarlo o buscarlo, sin espacios al principio ni al final y en minúsculas.
	 *
	 * @param email email como lo escribió el usuario
	 * @return email preparado
	 */
	private String normalizarEmail (String email) {

		return email.trim ().toLowerCase ();

	}

}
