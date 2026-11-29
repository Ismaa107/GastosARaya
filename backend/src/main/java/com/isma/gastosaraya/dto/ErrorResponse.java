package com.isma.gastosaraya.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formato común de todas las respuestas de error de la API: cuándo ocurrió, el código HTTP,
 * un mensaje general y, si el error es de validación, el mensaje de cada campo que no es válido.
 */
@Getter
@Setter
@NoArgsConstructor
public class ErrorResponse {

	// LinkedHashMap guarda los campos en el orden en que se añaden,
	// y empieza vacío para que mapaErrores nunca sea null.
	private LocalDateTime fecha;
	private int codigo;
	private String mensaje;
	private Map <String, String> errores = new LinkedHashMap <> ();

}
