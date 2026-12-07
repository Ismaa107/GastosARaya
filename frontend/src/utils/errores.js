/**
 * Devuelve el mensaje que se muestra al usuario cuando falla una petición a la API.
 * Si no hay respuesta, el backend no está disponible; si la hay, se usa el mensaje de su ErrorResponse.
 *
 * @param {Object} e error de axios
 * @returns {string} mensaje para el usuario
 */
export function obtenerMensajeError (e) {

	let mensaje;

	if (e.response === undefined) {

		mensaje = "No se puede conectar con el servidor. Inténtalo más tarde.";

	} else {

		mensaje = e.response.data.mensaje;

	}

	return mensaje;

}
