import AuthContext from "./AuthContext.js";
import {borrarSesion, guardarSesion, obtenerNombre, obtenerToken} from "../utils/sesionGuardada.js";

import {useState} from "react";

// props.children: lo que va entre las etiquetas del componente (<AuthProvider> ... </AuthProvider>).
// AuthContext.Provider: publica en el contexto el valor de "value" para todo lo que envuelve.
/**
 * Guarda la sesión del usuario (token y nombre) y la comparte con toda la aplicación.
 * Al arrancar, recupera la sesión guardada en el navegador, para no perderla al recargar.
 *
 * @param {Object} props propiedades del componente
 * @param {Object} props.children componentes que podrán usar la sesión
 */
function AuthProvider (props) {

	const [token, setToken] = useState (obtenerToken ());
	const [nombre, setNombre] = useState (obtenerNombre ());

	/**
	 * Inicia la sesión con los datos que devuelve el backend al iniciar sesión.
	 *
	 * @param {string} nuevoToken token JWT
	 * @param {string} nuevoNombre nombre del usuario
	 */
	function iniciarSesion (nuevoToken, nuevoNombre) {

		guardarSesion (nuevoToken, nuevoNombre);
		setToken (nuevoToken);
		setNombre (nuevoNombre);

	}

	/**
	 * Cierra la sesión: borra el token del navegador. El backend no guarda sesiones (stateless).
	 */
	function cerrarSesion () {

		borrarSesion ();
		setToken (null);
		setNombre (null);

	}

	const sesion = {token: token, nombre: nombre, iniciarSesion: iniciarSesion, cerrarSesion: cerrarSesion};

	return (
		<AuthContext.Provider value={sesion}>
			{props.children}
		</AuthContext.Provider>
	);

}

export default AuthProvider;
