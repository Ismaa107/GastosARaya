package com.isma.gastosaraya.repository;

import com.isma.gastosaraya.model.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a los usuarios en la base de datos.
 */
public interface UsuarioRepository extends JpaRepository <Usuario, Long> {

	/**
	 * Comprueba si ya hay un usuario registrado con ese email.
	 *
	 * @param email email sin espacios y en minúsculas
	 * @return true si el email ya está registrado
	 */
	boolean existsByEmail (String email);

	/**
	 * Busca un usuario por su email.
	 *
	 * @param email email sin espacios y en minúsculas
	 * @return el usuario, o vacío si no hay ninguno con ese email
	 */
	Optional <Usuario> findByEmail (String email);

}
