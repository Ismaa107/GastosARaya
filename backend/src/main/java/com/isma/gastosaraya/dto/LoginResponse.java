package com.isma.gastosaraya.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Respuesta de un inicio de sesión correcto: el token y el nombre para la barra superior.
 */
@Getter
@Setter
@NoArgsConstructor
public class LoginResponse {

	private String token;
	private String nombre;

}
