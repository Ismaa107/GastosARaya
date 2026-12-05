package com.isma.gastosaraya.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// @Email: comprueba que el texto tiene forma de email (algo@algo). No comprueba que el correo exista.
/**
 * Datos que envía React para crear una cuenta.
 */
@Getter
@Setter
@NoArgsConstructor
public class RegistroRequest {

	@NotBlank (message = "Introduce tu nombre.")
	@Size (max = 50, message = "El nombre no puede superar los 50 caracteres.")
	private String nombre;

	@NotBlank (message = "Introduce tu email.")
	@Email (message = "Introduce un email válido.")
	@Size (max = 100, message = "El email no puede superar los 100 caracteres.")
	private String email;

	@NotBlank (message = "Introduce una contraseña.")
	@Size (min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
	private String contrasena;

}
