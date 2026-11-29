package com.isma.gastosaraya.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// RuntimeException: excepción "no comprobada"; no obliga a poner throws ni try/catch
// en cada método por el que pasa. Los servicios la lanzan y la recoge Spring.
// @ResponseStatus: si nadie la captura, Spring responde con este código HTTP (404).
/**
 * Se lanza cuando se pide un recurso que no existe,
 * está eliminado o pertenece a otro usuario.
 * Se convierte en una respuesta 404.
 */
@ResponseStatus (HttpStatus.NOT_FOUND)
public class RecursoNoEncontradoException extends RuntimeException {

	/**
	 * Crea la excepción con el mensaje que verá el usuario.
	 *
	 * @param mensaje explicación del error
	 */
	public RecursoNoEncontradoException (String mensaje) {

		super (mensaje);

	}

}
