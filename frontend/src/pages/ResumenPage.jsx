import BloquePresupuesto from "../components/BloquePresupuesto.jsx";
import GraficoCategorias from "../components/GraficoCategorias.jsx";
import {formatearImporte} from "../utils/formato.js";
import {obtenerDashboard} from "../api/dashboardApi.js";
import {obtenerMensajeError} from "../utils/errores.js";

import {Alert, Box, CircularProgress, Paper, Stack, Typography} from "@mui/material";
import {useEffect, useState} from "react";

const NOMBRES_MESES = [
	"enero", "febrero", "marzo", "abril", "mayo", "junio",
	"julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
];

// useEffect con [recargas]: pide el resumen al empezar y otra vez cada vez que cambia el contador.
// recargas: contador que solo sirve para volver a pedir el resumen; al sumarle 1, el efecto se ejecuta de nuevo.
// NOMBRES_MESES [mes - 1]: los arrays empiezan en 0, así que diciembre (12) está en la posición 11.
// flex: 1: las dos tarjetas se reparten el ancho a partes iguales.
// color "text.secondary": el gris del tema para los textos secundarios (cambia solo con el tema oscuro).
// Alert con severity "warning" o "error": aviso naranja o rojo de Material UI, con su icono.
/**
 * Pantalla Resumen: aviso del presupuesto, total del mes, presupuesto restante, bloque del presupuesto
 * y gráfico por categoría.
 */
function ResumenPage () {

	const [dashboard, setDashboard] = useState (null);
	const [recargas, setRecargas] = useState (0);
	const [mensajeError, setMensajeError] = useState ("");

	useEffect (function cargarResumen () {

		/**
		 * Pide al backend el resumen del mes actual y lo guarda en el estado.
		 * Si falla, muestra el mensaje de error.
		 */
		async function cargarDashboard () {

			try {

				const datos = await obtenerDashboard ();
				setDashboard (datos);
				setMensajeError ("");

			} catch (e) {

				setMensajeError (obtenerMensajeError (e));

			}

		}

		cargarDashboard ();

	}, [recargas]);

	/**
	 * Vuelve a pedir el resumen después de fijar el presupuesto.
	 */
	function terminarGuardado () {

		setRecargas (recargas + 1);

	}

	let titulo = "Resumen";
	let contenido = null;

	if (dashboard !== null) {

		const presupuesto = dashboard.presupuesto;
		const textoRestante = presupuesto.importe === null ? "Sin presupuesto" : formatearImporte (presupuesto.restante);
		let aviso = null;

		if (presupuesto.estado === "AVISO" || presupuesto.estado === "SUPERADO") {

			const gravedad = presupuesto.estado === "AVISO" ? "warning" : "error";
			aviso = <Alert severity={gravedad}>{presupuesto.mensaje}</Alert>;

		}

		titulo = "Resumen de " + NOMBRES_MESES [dashboard.mes - 1] + " de " + dashboard.anio;
		contenido = (
			<Stack spacing={2}>
				{aviso}
				<Stack direction={{xs: "column", sm: "row"}} spacing={2}>
					<Paper sx={{p: 2, flex: 1}}>
						<Typography sx={{color: "text.secondary"}}>Total del mes</Typography>
						<Typography variant="h4">{formatearImporte (dashboard.totalMes)}</Typography>
					</Paper>
					<Paper sx={{p: 2, flex: 1}}>
						<Typography sx={{color: "text.secondary"}}>Presupuesto restante</Typography>
						<Typography variant="h4">{textoRestante}</Typography>
					</Paper>
				</Stack>
				<BloquePresupuesto anio={dashboard.anio} mes={dashboard.mes} presupuesto={presupuesto}
					alGuardar={terminarGuardado} />
				<GraficoCategorias totalesPorCategoria={dashboard.totalesPorCategoria} />
			</Stack>
		);

	} else if (mensajeError === "") {

		contenido = (
			<Box sx={{display: "flex", justifyContent: "center", p: 3}}>
				<CircularProgress aria-label="Cargando resumen" />
			</Box>
		);

	}

	return (
		<>
			<Typography variant="h5" sx={{mb: 2}}>{titulo}</Typography>
			{mensajeError !== "" && <Alert severity="error" sx={{mb: 2}}>{mensajeError}</Alert>}
			{contenido}
		</>
	);

}

export default ResumenPage;
