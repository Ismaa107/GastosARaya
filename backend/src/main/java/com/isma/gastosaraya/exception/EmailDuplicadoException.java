package com.isma.gastosaraya.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Se lanza al intentar registrar un email que ya tiene una cuenta (409).
 */
@ResponseStatus (HttpStatus.CONFLICT)
public class EmailDuplicadoException extends RuntimeException {

	/**
	 * Crea la excepción con el mensaje que verá el usuario.
	 *
	 * @param mensaje mensaje del error
	 */
	public EmailDuplicadoException (String mensaje) {

		super (mensaje);

	}

}
