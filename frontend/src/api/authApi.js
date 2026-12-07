import axiosClient from "./axiosClient.js";

/**
 * Crea una cuenta nueva.
 *
 * @param {Object} datos nombre, email y contrasena
 * @returns {Promise<Object>} usuario creado (id, nombre y email)
 */
export async function crearCuenta (datos) {

	const respuesta = await axiosClient.post ("/auth/registro", datos);
	return respuesta.data;

}

/**
 * Inicia sesión y obtiene el token.
 *
 * @param {Object} datos email y contrasena
 * @returns {Promise<Object>} token y nombre del usuario
 */
export async function pedirToken (datos) {

	const respuesta = await axiosClient.post ("/auth/login", datos);
	return respuesta.data;

}
