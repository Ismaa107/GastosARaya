import AuthContext from "../context/AuthContext.js";
import {crearCuenta, pedirToken} from "../api/authApi.js";

import {Alert, Box, Button, Container, Paper, Stack, TextField, Typography} from "@mui/material";
import {useContext, useState} from "react";

// sx: estilos de Material UI escritos como un objeto (p = relleno, mt = margen superior; cada unidad son 8 px).
// Las llaves dobles son una expresión de JavaScript {...} que contiene un objeto {p: 3}.
// Stack: coloca sus elementos uno debajo de otro, separados por "spacing".
// {condicion && <Componente />}: el componente solo se muestra si la condición se cumple.
// evento.preventDefault (): evita que el navegador recargue la página al enviar el formulario.
/**
 * Pantalla de acceso con un formulario que sirve para iniciar sesión o para crear una cuenta.
 */
function AccesoPage () {

	const sesion = useContext (AuthContext);

	const [modoRegistro, setModoRegistro] = useState (false);
	const [nombre, setNombre] = useState ("");
	const [email, setEmail] = useState ("");
	const [contrasena, setContrasena] = useState ("");
	const [errores, setErrores] = useState ({});
	const [mensajeError, setMensajeError] = useState ("");
	const [mensajeExito, setMensajeExito] = useState ("");

	/**
	 * Guarda el nombre escrito.
	 *
	 * @param {Object} evento evento del campo de texto
	 */
	function cambiarNombre (evento) {

		setNombre (evento.target.value);

	}

	/**
	 * Guarda el email escrito.
	 *
	 * @param {Object} evento evento del campo de texto
	 */
	function cambiarEmail (evento) {

		setEmail (evento.target.value);

	}

	/**
	 * Guarda la contraseña escrita.
	 *
	 * @param {Object} evento evento del campo de texto
	 */
	function cambiarContrasena (evento) {

		setContrasena (evento.target.value);

	}

	/**
	 * Cambia entre iniciar sesión y crear cuenta, y borra los mensajes anteriores.
	 */
	function cambiarModo () {

		setModoRegistro (!modoRegistro);
		borrarMensajes ();

	}

	/**
	 * Borra los errores y los mensajes que se están mostrando.
	 */
	function borrarMensajes () {

		setErrores ({});
		setMensajeError ("");
		setMensajeExito ("");

	}

	/**
	 * Envía el formulario al backend: crea la cuenta o inicia la sesión, según el modo.
	 *
	 * @param {Object} evento evento de envío del formulario
	 */
	async function enviarFormulario (evento) {

		evento.preventDefault ();
		borrarMensajes ();

		try {

			if (modoRegistro) {

				await crearCuenta ({nombre: nombre, email: email, contrasena: contrasena});
				setModoRegistro (false);
				setContrasena ("");
				setMensajeExito ("Cuenta creada. Ya puedes iniciar sesión.");

			} else {

				const datos = await pedirToken ({email: email, contrasena: contrasena});
				sesion.iniciarSesion (datos.token, datos.nombre);

			}

		} catch (e) {

			mostrarError (e);

		}

	}

	/**
	 * Muestra el error recibido: el mensaje general y, si los hay, los errores de cada campo.
	 * Si no hay respuesta, el backend no está disponible.
	 *
	 * @param {Object} e error de axios
	 */
	function mostrarError (e) {

		if (e.response === undefined) {

			setMensajeError ("No se puede conectar con el servidor. Inténtalo más tarde.");

		} else {

			setMensajeError (e.response.data.mensaje);
			setErrores (e.response.data.errores);

		}

	}

	const titulo = modoRegistro ? "Crear cuenta" : "Iniciar sesión";
	const textoCambio = modoRegistro ? "¿Ya tienes cuenta? Inicia sesión." : "¿No tienes cuenta? Crea una.";

	return (
		<Container maxWidth="xs">
			<Paper sx={{p: 3, mt: 8}}>
				<Typography variant="h5" sx={{mb: 2}}>Gastos a Raya · {titulo}</Typography>
				<Box component="form" onSubmit={enviarFormulario}>
					<Stack spacing={2}>
						{mensajeExito !== "" && <Alert severity="success">{mensajeExito}</Alert>}
						{mensajeError !== "" && <Alert severity="error">{mensajeError}</Alert>}
						{modoRegistro && (
							<TextField label="Nombre" value={nombre} onChange={cambiarNombre}
								error={errores.nombre !== undefined} helperText={errores.nombre} />
						)}
						<TextField label="Email" value={email} onChange={cambiarEmail}
							error={errores.email !== undefined} helperText={errores.email} />
						<TextField label="Contraseña" type="password" value={contrasena} onChange={cambiarContrasena}
							error={errores.contrasena !== undefined} helperText={errores.contrasena} />
						<Button type="submit" variant="contained">{titulo}</Button>
						<Button onClick={cambiarModo}>{textoCambio}</Button>
					</Stack>
				</Box>
			</Paper>
		</Container>
	);

}

export default AccesoPage;
