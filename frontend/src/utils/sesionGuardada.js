// localStorage: pequeño almacén de textos del navegador, propio de cada web (aquí, de localhost:5173).
// Lo guardado sigue ahí aunque se recargue la página o se cierre el navegador, hasta que se borra.
const CLAVE_TOKEN = "token";
const CLAVE_NOMBRE = "nombre";

/**
 * Devuelve el token guardado en el navegador.
 *
 * @returns {string|null} token, o null si no hay sesión
 */
export function obtenerToken () {

	return localStorage.getItem (CLAVE_TOKEN);

}

/**
 * Devuelve el nombre del usuario guardado en el navegador.
 *
 * @returns {string|null} nombre, o null si no hay sesión
 */
export function obtenerNombre () {

	return localStorage.getItem (CLAVE_NOMBRE);

}

/**
 * Guarda en el navegador el token y el nombre que devuelve el inicio de sesión.
 *
 * @param {string} token token JWT
 * @param {string} nombre nombre del usuario
 */
export function guardarSesion (token, nombre) {

	localStorage.setItem (CLAVE_TOKEN, token);
	localStorage.setItem (CLAVE_NOMBRE, nombre);

}

/**
 * Borra del navegador el token y el nombre.
 */
export function borrarSesion () {

	localStorage.removeItem (CLAVE_TOKEN);
	localStorage.removeItem (CLAVE_NOMBRE);

}
