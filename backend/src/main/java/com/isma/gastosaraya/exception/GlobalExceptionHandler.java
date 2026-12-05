package com.isma.gastosaraya.exception;

import com.isma.gastosaraya.dto.ErrorResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;

// @RestControllerAdvice: clase que vigila a todos los controladores. Cuando alguno
// lanza una excepción, Spring busca aquí el método que la maneja y devuelve su
// resultado como JSON, en lugar del error por defecto.
/**
 * Convierte todas las excepciones de la API en respuestas de error con el
 * formato común de ErrorResponse.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	// Logger: escribe mensajes en la consola del servidor.
	// Los detalles internos de un error se apuntan aquí, nunca en la respuesta al usuario.
	private static final Logger log = LoggerFactory.getLogger (GlobalExceptionHandler.class);

	// @ExceptionHandler: indica qué excepción maneja el método.
	// @ResponseStatus: el código HTTP de la respuesta, como en los controladores.
	/**
	 * Maneja los recursos que no existen, están eliminados o son de otro usuario.
	 *
	 * @param e excepción lanzada por un servicio
	 * @return respuesta de error con código 404
	 */
	@ExceptionHandler (RecursoNoEncontradoException.class)
	@ResponseStatus (HttpStatus.NOT_FOUND)
	public ErrorResponse manejarRecursoNoEncontrado (RecursoNoEncontradoException e) {

		return crearRespuesta (HttpStatus.NOT_FOUND, e.getMessage ());

	}

	/**
	 * Responde 409 cuando se intenta registrar un email que ya existe.
	 *
	 * @param e excepción lanzada por un servicio
	 * @return respuesta de error con código 409
	 */
	@ExceptionHandler (EmailDuplicadoException.class)
	@ResponseStatus (HttpStatus.CONFLICT)
	public ErrorResponse manejarEmailDuplicado (EmailDuplicadoException e) {

		return crearRespuesta (HttpStatus.CONFLICT, e.getMessage ());

	}

	/**
	 * Responde 401 cuando el email o la contraseña del inicio de sesión no son correctos.
	 *
	 * @param e excepción lanzada por el servicio
	 * @return respuesta de error con código 401
	 */
	@ExceptionHandler (CredencialesIncorrectasException.class)
	@ResponseStatus (HttpStatus.UNAUTHORIZED)
	public ErrorResponse manejarCredencialesIncorrectas (CredencialesIncorrectasException e) {

		return crearRespuesta (HttpStatus.UNAUTHORIZED, e.getMessage ());

	}

	/**
	 * Responde 400 cuando el año o el mes de la ruta están fuera de rango.
	 *
	 * @param e excepción lanzada por un servicio
	 * @return respuesta de error con código 400
	 */
	@ExceptionHandler (PeriodoNoValidoException.class)
	@ResponseStatus (HttpStatus.BAD_REQUEST)
	public ErrorResponse manejarPeriodoNoValido (PeriodoNoValidoException e) {

		return crearRespuesta (HttpStatus.BAD_REQUEST, e.getMessage ());

	}

	// AuthenticationException: la lanza Spring Security cuando una ruta protegida
	// llega sin token o con un token que no es válido o ha caducado.
	/**
	 * Responde 401 cuando una petición a una ruta protegida no trae un token válido.
	 *
	 * @param e excepción lanzada por Spring Security
	 * @return respuesta de error con código 401
	 */
	@ExceptionHandler (AuthenticationException.class)
	@ResponseStatus (HttpStatus.UNAUTHORIZED)
	public ErrorResponse manejarNoAutenticado (AuthenticationException e) {

		return crearRespuesta (HttpStatus.UNAUTHORIZED, "Inicia sesión para continuar.");

	}

	// MethodArgumentNotValidException: la lanza @Valid cuando alguna regla del DTO no se cumple.
	// getFieldErrors () trae cada campo con el "message" de su anotación.
	/**
	 * Maneja los datos que no cumplen las reglas del DTO e indica el error de cada campo.
	 * Si un campo incumple varias reglas, se muestra solo la primera.
	 *
	 * @param e excepción lanzada por la validación con @Valid
	 * @return respuesta de error con código 400 y los campos con error
	 */
	@ExceptionHandler (MethodArgumentNotValidException.class)
	@ResponseStatus (HttpStatus.BAD_REQUEST)
	public ErrorResponse manejarDatosNoValidos (MethodArgumentNotValidException e) {

		ErrorResponse errorResponse = crearRespuesta (HttpStatus.BAD_REQUEST, "Hay datos que no son válidos.");

		for (FieldError fe : e.getBindingResult ().getFieldErrors ()) {

			if (!errorResponse.getErrores ().containsKey (fe.getField ())) {

				errorResponse.getErrores ().put (fe.getField (), fe.getDefaultMessage ());

			}

		}

		return errorResponse;

	}

	// HttpMessageNotReadableException: el JSON no se puede convertir en el DTO
	// (está mal escrito, "PAYPAL" no es un MetodoPago, "abc" no es un importe, etc).
	/**
	 * Maneja los cuerpos de petición que no se pueden leer.
	 *
	 * @param e excepción lanzada al convertir el JSON
	 * @return respuesta de error con código 400
	 */
	@ExceptionHandler (HttpMessageNotReadableException.class)
	@ResponseStatus (HttpStatus.BAD_REQUEST)
	public ErrorResponse manejarFormatoNoValido (HttpMessageNotReadableException e) {

		return crearRespuesta (HttpStatus.BAD_REQUEST, "Los datos enviados no tienen formato válido.");

	}

	/**
	 * Maneja los valores de la ruta o de los parámetros con un tipo incorrecto,
	 * como un id que no es un número.
	 *
	 * @param e excepción lanzada al convertir el valor
	 * @return respuesta de error con código 400
	 */
	@ExceptionHandler (MethodArgumentTypeMismatchException.class)
	@ResponseStatus (HttpStatus.BAD_REQUEST)
	public ErrorResponse manejarTipoNoValido (MethodArgumentTypeMismatchException e) {

		return crearRespuesta (HttpStatus.BAD_REQUEST, "El valor %s no es válido para %s.".formatted (e.getValue (), e.getName ()));

	}

	/**
	 * Maneja las peticiones a rutas que no existen.
	 *
	 * @param e excepción lanzada por Spring al no encontrar la ruta
	 * @return respuesta de error con código 404
	 */
	@ExceptionHandler (NoResourceFoundException.class)
	@ResponseStatus (HttpStatus.NOT_FOUND)
	public ErrorResponse manejarRutaNoEncontrada (NoResourceFoundException e) {

		return crearRespuesta (HttpStatus.NOT_FOUND, "No existe la ruta solicitada.");

	}

	/**
	 * Maneja las peticiones con un método HTTP que la ruta no admite.
	 *
	 * @param e excepción lanzada por Spring
	 * @return respuesta de error con código 405
	 */
	@ExceptionHandler (HttpRequestMethodNotSupportedException.class)
	@ResponseStatus (HttpStatus.METHOD_NOT_ALLOWED)
	public ErrorResponse manejarMetodoNoAdmitido (HttpRequestMethodNotSupportedException e) {

		return crearRespuesta (HttpStatus.METHOD_NOT_ALLOWED, "Esta ruta no admite el método %s.".formatted (e.getMethod ()));

	}

	// Último recurso: cualquier error no previsto.
	// El detalle completo va al log del servidor, el usuario solo recibe un mensaje general.
	/**
	 * Maneja cualquier error inesperado.
	 *
	 * @param e excepción no prevista
	 * @return respuesta de error con código 500
	 */
	@ExceptionHandler (Exception.class)
	@ResponseStatus (HttpStatus.INTERNAL_SERVER_ERROR)
	public ErrorResponse manejarErrorInesperado (Exception e) {

		log.error ("Error inesperado.", e);

		return crearRespuesta (HttpStatus.INTERNAL_SERVER_ERROR, "Ha ocurrido un error inesperado.");

	}

	/**
	 * Crea una respuesta de error con la fecha actual, el código y el mensaje.
	 *
	 * @param status código HTTP del error
	 * @param mensaje mensaje para el usuario
	 * @return respuesta de error sin campos con error
	 */
	private ErrorResponse crearRespuesta (HttpStatus status, String mensaje) {

		ErrorResponse errorResponse = new ErrorResponse ();
		errorResponse.setFecha (LocalDateTime.now ());
		errorResponse.setCodigo (status.value ());
		errorResponse.setMensaje (mensaje);

		return errorResponse;

	}

}
