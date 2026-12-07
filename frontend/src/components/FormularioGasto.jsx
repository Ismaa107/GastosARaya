import {crearGasto, editarGasto} from "../api/gastosApi.js";
import {obtenerFechaHoy} from "../utils/formato.js";

import {Alert, Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, Stack, TextField} from "@mui/material";
import {useState} from "react";

const ID_CATEGORIA_OTROS = 10;

const LISTA_METODOS_PAGO = [
	{valor: "EFECTIVO", nombre: "Efectivo"},
	{valor: "TARJETA", nombre: "Tarjeta"},
	{valor: "TRANSFERENCIA", nombre: "Transferencia"},
	{valor: "BIZUM", nombre: "Bizum"}
];

// Dialog: ventana que aparece encima de la pantalla. DialogTitle, DialogContent y DialogActions son su título,
// su contenido y la fila de botones. onClose se ejecuta al pulsar fuera del diálogo o la tecla Esc.
// type="date": campo de fecha del navegador, con calendario. Su valor siempre tiene la forma aaaa-mm-dd, como la API.
// slotProps={{inputLabel: {shrink: true}}}: deja la etiqueta arriba para que no tape el formato de la fecha.
// multiline con rows: campo de texto de varias líneas.
// Number (texto): convierte un texto en número ("12.5" pasa a ser 12.5).
/**
 * Diálogo con el formulario para crear un gasto nuevo o editar uno existente.
 *
 * @param {Object} props propiedades del componente
 * @param {Object|null} props.gasto gasto que se edita, o null si es uno nuevo
 * @param {Array} props.listaCategorias categorías para el desplegable
 * @param {Function} props.alCerrar función que cierra el diálogo sin guardar
 * @param {Function} props.alGuardar función que se ejecuta después de guardar
 */
function FormularioGasto (props) {

	const esNuevo = props.gasto === null;
	const [nombre, setNombre] = useState (esNuevo ? "" : props.gasto.nombre);
	const [importe, setImporte] = useState (esNuevo ? "" : props.gasto.importe);
	const [fecha, setFecha] = useState (esNuevo ? obtenerFechaHoy () : props.gasto.fecha);
	const [categoriaId, setCategoriaId] = useState (esNuevo ? ID_CATEGORIA_OTROS : props.gasto.categoriaId);
	const [metodoPago, setMetodoPago] = useState (esNuevo || props.gasto.metodoPago === null ? "" : props.gasto.metodoPago);
	const [descripcion, setDescripcion] = useState (esNuevo || props.gasto.descripcion === null ? "" : props.gasto.descripcion);
	const [errores, setErrores] = useState ({});
	const [mensajeError, setMensajeError] = useState ("");

	/**
	 * Guarda el nombre escrito.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarNombre (evento) {

		setNombre (evento.target.value);

	}

	/**
	 * Guarda el importe escrito.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarImporte (evento) {

		setImporte (evento.target.value);

	}

	/**
	 * Guarda la fecha elegida.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarFecha (evento) {

		setFecha (evento.target.value);

	}

	/**
	 * Guarda la categoría elegida.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarCategoria (evento) {

		setCategoriaId (evento.target.value);

	}

	/**
	 * Guarda el método de pago elegido.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarMetodoPago (evento) {

		setMetodoPago (evento.target.value);

	}

	/**
	 * Guarda la descripción escrita.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarDescripcion (evento) {

		setDescripcion (evento.target.value);

	}

	/**
	 * Envía el gasto al backend: lo crea si es nuevo o guarda los cambios si ya existía.
	 * Los campos vacíos se envían como null para que el backend aplique sus reglas.
	 */
	async function guardarGasto () {

		const datos = {
			nombre: nombre,
			importe: importe === "" ? null : Number (importe),
			fecha: fecha === "" ? null : fecha,
			categoriaId: categoriaId,
			metodoPago: metodoPago === "" ? null : metodoPago,
			descripcion: descripcion === "" ? null : descripcion
		};

		setMensajeError ("");
		setErrores ({});

		try {

			if (esNuevo) {

				await crearGasto (datos);

			} else {

				await editarGasto (props.gasto.id, datos);

			}

			props.alGuardar ();

		} catch (e) {

			mostrarError (e);

		}

	}

	/**
	 * Muestra el error de la API: el mensaje general y, si los hay, los errores de cada campo.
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

	/**
	 * Crea la opción del desplegable de una categoría.
	 *
	 * @param {Object} c categoría de la lista
	 * @returns {JSX.Element} opción de la categoría
	 */
	function crearOpcionCategoria (c) {

		return <MenuItem key={c.id} value={c.id}>{c.nombre}</MenuItem>;

	}

	/**
	 * Crea la opción del desplegable de un método de pago.
	 *
	 * @param {Object} m método de pago de la lista
	 * @returns {JSX.Element} opción del método de pago
	 */
	function crearOpcionMetodo (m) {

		return <MenuItem key={m.valor} value={m.valor}>{m.nombre}</MenuItem>;

	}

	const titulo = esNuevo ? "Nuevo gasto" : "Editar gasto";

	return (
		<Dialog open={true} onClose={props.alCerrar} fullWidth maxWidth="sm">
			<DialogTitle>{titulo}</DialogTitle>
			<DialogContent>
				<Stack spacing={2} sx={{mt: 1}}>
					{mensajeError !== "" && <Alert severity="error">{mensajeError}</Alert>}
					<TextField label="Nombre" value={nombre} onChange={cambiarNombre}
						error={errores.nombre !== undefined} helperText={errores.nombre} />
					<TextField label="Importe (€)" type="number" value={importe} onChange={cambiarImporte}
						error={errores.importe !== undefined} helperText={errores.importe} />
					<TextField label="Fecha" type="date" value={fecha} onChange={cambiarFecha}
						slotProps={{inputLabel: {shrink: true}}}
						error={errores.fecha !== undefined} helperText={errores.fecha} />
					<TextField select label="Categoría" value={categoriaId} onChange={cambiarCategoria}
						error={errores.categoriaId !== undefined} helperText={errores.categoriaId}>
						{props.listaCategorias.map (crearOpcionCategoria)}
					</TextField>
					<TextField select label="Método de pago" value={metodoPago} onChange={cambiarMetodoPago}>
						<MenuItem value="">Sin indicar</MenuItem>
						{LISTA_METODOS_PAGO.map (crearOpcionMetodo)}
					</TextField>
					<TextField label="Descripción" value={descripcion} onChange={cambiarDescripcion} multiline rows={2}
						error={errores.descripcion !== undefined} helperText={errores.descripcion} />
				</Stack>
			</DialogContent>
			<DialogActions>
				<Button onClick={props.alCerrar}>Cancelar</Button>
				<Button variant="contained" onClick={guardarGasto}>Guardar</Button>
			</DialogActions>
		</Dialog>
	);

}

export default FormularioGasto;
