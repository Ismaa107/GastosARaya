import {borrarSesion, obtenerToken} from "../utils/sesionGuardada.js";

import axios from "axios";

const URL_API = "http://localhost:8080/api";

// axios.create: crea un cliente con una configuración común (la URL base).
// Así cada petición solo indica su ruta: axiosClient.get ("/gastos").
const axiosClient = axios.create ({baseURL: URL_API});

/**
 * Añade a la petición la cabecera "Authorization: Bearer <token>" si hay sesión.
 *
 * @param {Object} config configuración de la petición que va a salir
 * @returns {Object} la misma configuración, con la cabecera añadida
 */
function anadirToken (config) {

	const token = obtenerToken ();

	if (token) {

		config.headers.Authorization = `Bearer ${token}`;

	}

	return config;

}

/**
 * Deja pasar sin cambios las respuestas correctas (2xx).
 *
 * @param {Object} respuesta respuesta del backend
 * @returns {Object} la misma respuesta
 */
function devolverRespuesta (respuesta) {

	return respuesta;

}

/**
 * Revisa las respuestas con error. Si el backend responde 401 y había sesión, el token ha
 * caducado o no es válido: se borra la sesión y se recarga la página para volver al acceso.
 *
 * @param {Object} e error de axios
 * @returns {Promise} promesa rechazada con el mismo error, para que llegue al catch de quien llamó
 */
function tratarError (e) {

	const sesionCaducada = e.response !== undefined && e.response.status === 401 && obtenerToken () !== null;

	if (sesionCaducada) {

		borrarSesion ();
		window.location.reload ();

	}

	return Promise.reject (e);

}

// Interceptores: funciones que axios ejecuta en todas las peticiones (antes de enviarlas) y en todas
// las respuestas (antes de entregarlas). Es la idea del JwtAuthFilter del backend, en el navegador.
axiosClient.interceptors.request.use (anadirToken);
axiosClient.interceptors.response.use (devolverRespuesta, tratarError);

export default axiosClient;
