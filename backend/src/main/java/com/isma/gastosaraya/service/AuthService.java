package com.isma.gastosaraya.service;

import com.isma.gastosaraya.dto.RegistroRequest;
import com.isma.gastosaraya.dto.UsuarioResponse;
import com.isma.gastosaraya.exception.EmailDuplicadoException;
import com.isma.gastosaraya.mapper.UsuarioMapper;
import com.isma.gastosaraya.model.Usuario;
import com.isma.gastosaraya.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Contiene la lógica de registro???y, desde el paso 5.4, la de inicio de sesión???.
 */
@Service
public class AuthService {

	private final UsuarioRepository usuarioRepository;
	private final UsuarioMapper usuarioMapper;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Crea el servicio con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param repository acceso a los usuarios en la base de datos
	 * @param mapper conversor entre la entidad Usuario y sus DTOs
	 * @param encoder codificador de contraseñas (BCrypt)
	 */
	public AuthService (UsuarioRepository repository, UsuarioMapper mapper, PasswordEncoder encoder) {

		this.usuarioRepository = repository;
		this.usuarioMapper = mapper;
		this.passwordEncoder = encoder;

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

		String email = request.getEmail ().trim ().toLowerCase ();

		if (usuarioRepository.existsByEmail (email)) {

			throw new EmailDuplicadoException ("Ya existe una cuenta con ese email.");

		}

		String hashContrasena = passwordEncoder.encode (request.getContrasena());
		Usuario usuario = usuarioMapper.convertirAEntidad (request, email, hashContrasena);
		Usuario usuarioGuardado = usuarioRepository.save (usuario);

		return usuarioMapper.convertirAResponse (usuarioGuardado);

	}

}
