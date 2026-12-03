package com.isma.gastosaraya.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Se lanza cuando el email o la contraseña de un inicio de sesión no son correctos (401).
 */
@ResponseStatus (HttpStatus.UNAUTHORIZED)
public class CredencialesIncorrectasException extends RuntimeException {

	/**
	 * Crea la excepción con el mensaje que verá el usuario.
	 *
	 * @param mensaje mensaje del error
	 */
	public CredencialesIncorrectasException (String mensaje) {

		super (mensaje);

	}

}
