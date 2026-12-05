package com.isma.gastosaraya.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Se lanza cuando el año o el mes de la ruta están fuera del rango permitido (responde 400).
 */
@ResponseStatus (HttpStatus.BAD_REQUEST)
public class PeriodoNoValidoException extends RuntimeException {

	/**
	 * Crea la excepción con el mensaje que verá el usuario.
	 *
	 * @param mensaje explicación del error
	 */
	public PeriodoNoValidoException (String mensaje) {

		super (mensaje);

	}

}
