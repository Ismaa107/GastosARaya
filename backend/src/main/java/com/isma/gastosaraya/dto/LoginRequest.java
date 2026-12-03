package com.isma.gastosaraya.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos que envía React para iniciar sesión.
 * Solo se exige que lleguen: si el email y la contraseña
 * no coinciden con una cuenta, lo decide el servicio.
 */
@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {

	@NotBlank (message = "Introduce tu email.")
	private String email;

	@NotBlank (message = "Introduce tu contraseña.")
	private String contrasena;

}
