import {fijarPresupuesto} from "../api/presupuestosApi.js";
import {formatearImporte, formatearPorcentaje} from "../utils/formato.js";

import {Alert, Button, LinearProgress, Paper, Stack, TextField, Typography} from "@mui/material";
import {useState} from "react";

const COLORES_ESTADO = {NORMAL: "success", AVISO: "warning", SUPERADO: "error"};

// COLORES_ESTADO [estado]: un objeto se puede usar como un Map de Java; con corchetes se lee el valor de una clave
// guardada en una variable (COLORES_ESTADO ["AVISO"] da "warning").
// LinearProgress con variant="determinate": barra de progreso que se llena según "value", de 0 a 100.
// color "success", "warning" y "error": verde, naranja y rojo del tema de Material UI.
// Math.min (a, b): el menor de los dos números; así la barra no pasa de 100 aunque el gasto supere el presupuesto.
/**
 * Bloque del presupuesto del mes: estado con su barra y mensaje, y formulario para fijar el importe.
 *
 * @param {Object} props propiedades del componente
 * @param {number} props.anio año del resumen
 * @param {number} props.mes mes del resumen (de 1 a 12)
 * @param {Object} props.presupuesto estado del presupuesto del mes, tal como llega de la API
 * @param {Function} props.alGuardar función que se ejecuta después de fijar el presupuesto
 */
function BloquePresupuesto (props) {

	const presupuesto = props.presupuesto;
	const [importe, setImporte] = useState (presupuesto.importe === null ? "" : presupuesto.importe);
	const [errores, setErrores] = useState ({});
	const [mensajeError, setMensajeError] = useState ("");

	/**
	 * Guarda el importe escrito.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarImporte (evento) {

		setImporte (evento.target.value);

	}

	/**
	 * Envía el importe al backend para fijar el presupuesto del mes.
	 * Un importe vacío se envía como null para que el backend aplique sus reglas.
	 */
	async function guardarPresupuesto () {

		setMensajeError ("");
		setErrores ({});

		try {

			await fijarPresupuesto (props.anio, props.mes, importe === "" ? null : Number (importe));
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

	let contenidoEstado;

	if (presupuesto.importe === null) {

		contenidoEstado = <Typography>Aún no has fijado el presupuesto de este mes.</Typography>;

	} else {

		contenidoEstado = (
			<>
				<Typography>
					{formatearImporte (presupuesto.totalGastado)} de {formatearImporte (presupuesto.importe)} ({formatearPorcentaje (presupuesto.porcentaje)})
				</Typography>
				<LinearProgress variant="determinate" value={Math.min (presupuesto.porcentaje, 100)}
					color={COLORES_ESTADO [presupuesto.estado]} sx={{height: 10, borderRadius: 5}} />
				<Typography>{presupuesto.mensaje}</Typography>
			</>
		);

	}

	return (
		<Paper sx={{p: 2}}>
			<Stack spacing={2}>
				<Typography variant="h6">Presupuesto del mes</Typography>
				{contenidoEstado}
				{mensajeError !== "" && <Alert severity="error">{mensajeError}</Alert>}
				<Stack direction={{xs: "column", sm: "row"}} spacing={2}>
					<TextField label="Importe del presupuesto (€)" type="number" value={importe} onChange={cambiarImporte}
						error={errores.importe !== undefined} helperText={errores.importe} />
					<Button variant="contained" onClick={guardarPresupuesto}>Fijar presupuesto</Button>
				</Stack>
			</Stack>
		</Paper>
	);

}

export default BloquePresupuesto;
