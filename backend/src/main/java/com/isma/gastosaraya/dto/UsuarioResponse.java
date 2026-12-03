package com.isma.gastosaraya.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos de un usuario que devuelve la API. Nunca incluye la contraseña.
 */
@Getter
@Setter
@NoArgsConstructor
public class UsuarioResponse {

	private Long id;
	private String nombre;
	private String email;

}
