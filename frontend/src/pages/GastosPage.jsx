import FilaGasto from "../components/FilaGasto.jsx";
import FormularioGasto from "../components/FormularioGasto.jsx";
import {borrarGasto, descargarCsv, obtenerGastos} from "../api/gastosApi.js";
import {formatearImporte} from "../utils/formato.js";
import {obtenerCategorias} from "../api/categoriasApi.js";
import {obtenerMensajeError} from "../utils/errores.js";

import {Alert, Box, Button, CircularProgress, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle, MenuItem, Paper, Snackbar, Stack, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, TextField, Typography} from "@mui/material";
import {useEffect, useState} from "react";

// useEffect con [] al final: ejecuta su función una sola vez, después de dibujar la pantalla por primera vez
// (en desarrollo, dos veces por StrictMode). Aquí se usa para pedir las categorías al backend.
// useEffect con [categoriaId, texto, recargas]: se ejecuta al empezar y otra vez cada vez que cambia alguno de esos valores.
// recargas: contador que solo sirve para volver a pedir la lista; al sumarle 1, el efecto se ejecuta de nuevo.
// finally: se ejecuta siempre al terminar el try, haya ido bien o haya saltado el catch (como en Java).
// CircularProgress: círculo que gira mientras se espera una respuesta.
// TextField con select: campo desplegable; cada opción es un MenuItem y "value" es lo que se guarda al elegirla.
// Stack con direction {xs: "column", sm: "row"}: en el móvil, los filtros van uno debajo de otro; desde 600 px, en fila.
// flexWrap "wrap" con useFlexGap: si los elementos de una fila no caben, pasan a la línea siguiente con el mismo espacio.
// TableContainer con component={Paper}: caja con fondo y sombra para la tabla; si no cabe a lo ancho (móvil), se desplaza en horizontal.
// TableHead y TableBody: la fila de títulos y las filas de datos. size="small" hace las filas más bajas.
// key: React necesita un valor único en cada elemento de una lista para saber qué fila es cada una; se usa el id.
// DialogContentText: texto del contenido de un diálogo, con el estilo de Material UI.
// Snackbar: aviso pequeño que aparece abajo y desaparece solo después de autoHideDuration milisegundos.
// URL.createObjectURL: crea una dirección temporal para un archivo que está en la memoria del navegador.
// Un enlace <a> con "download" descarga lo que apunta en lugar de abrirlo; click () lo pulsa sin mostrarlo en la página.
// URL.revokeObjectURL: libera esa dirección temporal cuando ya no hace falta.
/**
 * Pantalla Gastos: filtros, tabla con los gastos activos del usuario, diálogos para crear, editar y borrar,
 * y exportación a CSV.
 */
function GastosPage () {

	const [listaGastos, setListaGastos] = useState ([]);
	const [listaCategorias, setListaCategorias] = useState ([]);
	const [categoriaId, setCategoriaId] = useState ("");
	const [texto, setTexto] = useState ("");
	const [recargas, setRecargas] = useState (0);
	const [cargando, setCargando] = useState (true);
	const [formularioAbierto, setFormularioAbierto] = useState (false);
	const [gastoEditado, setGastoEditado] = useState (null);
	const [gastoABorrar, setGastoABorrar] = useState (null);
	const [errorBorrado, setErrorBorrado] = useState ("");
	const [mensajeExito, setMensajeExito] = useState ("");
	const [mensajeError, setMensajeError] = useState ("");

	useEffect (function cargarCategoriasAlEmpezar () {

		/**
		 * Pide las categorías al backend y las guarda en el estado.
		 * Si falla, muestra el mensaje de error.
		 */
		async function cargarCategorias () {

			try {

				const categorias = await obtenerCategorias ();
				setListaCategorias (categorias);

			} catch (e) {

				setMensajeError (obtenerMensajeError (e));

			}

		}

		cargarCategorias ();

	}, []);

	useEffect (function cargarGastosConFiltros () {

		/**
		 * Pide al backend los gastos que cumplen los filtros y los guarda en el estado.
		 * Un filtro vacío se envía como null, es decir, sin filtro. Si falla, muestra el mensaje de error.
		 */
		async function cargarGastos () {

			const filtroCategoria = categoriaId === "" ? null : categoriaId;
			const filtroTexto = texto === "" ? null : texto;

			try {

				const gastos = await obtenerGastos (filtroCategoria, filtroTexto);
				setListaGastos (gastos);
				setMensajeError ("");

			} catch (e) {

				setMensajeError (obtenerMensajeError (e));

			} finally {

				setCargando (false);

			}

		}

		cargarGastos ();

	}, [categoriaId, texto, recargas]);

	/**
	 * Guarda la categoría elegida en el desplegable.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarCategoria (evento) {

		setCategoriaId (evento.target.value);

	}

	/**
	 * Guarda el texto escrito en el buscador.
	 *
	 * @param {Object} evento evento del cambio
	 */
	function cambiarTexto (evento) {

		setTexto (evento.target.value);

	}

	/**
	 * Deja los dos filtros vacíos para volver a ver todos los gastos.
	 */
	function limpiarFiltros () {

		setCategoriaId ("");
		setTexto ("");

	}

	/**
	 * Abre el formulario vacío para crear un gasto.
	 */
	function abrirNuevoGasto () {

		setGastoEditado (null);
		setFormularioAbierto (true);

	}

	/**
	 * Abre el formulario con los datos de un gasto para editarlo.
	 *
	 * @param {Object} gasto gasto que se quiere editar
	 */
	function abrirEdicion (gasto) {

		setGastoEditado (gasto);
		setFormularioAbierto (true);

	}

	/**
	 * Cierra el formulario sin guardar.
	 */
	function cerrarFormulario () {

		setFormularioAbierto (false);

	}

	/**
	 * Cierra el formulario después de guardar y vuelve a pedir la lista.
	 */
	function terminarGuardado () {

		setFormularioAbierto (false);
		setRecargas (recargas + 1);

	}

	/**
	 * Abre el diálogo que pide confirmación para borrar un gasto.
	 *
	 * @param {Object} gasto gasto que se quiere borrar
	 */
	function abrirConfirmacion (gasto) {

		setErrorBorrado ("");
		setGastoABorrar (gasto);

	}

	/**
	 * Cierra el diálogo de confirmación sin borrar.
	 */
	function cancelarBorrado () {

		setGastoABorrar (null);

	}

	/**
	 * Borra el gasto confirmado, avisa con un mensaje y vuelve a pedir la lista.
	 * Si falla, el error se muestra dentro del diálogo.
	 */
	async function confirmarBorrado () {

		try {

			await borrarGasto (gastoABorrar.id);
			setGastoABorrar (null);
			setMensajeExito ("Gasto borrado.");
			setRecargas (recargas + 1);

		} catch (e) {

			setErrorBorrado (obtenerMensajeError (e));

		}

	}

	/**
	 * Oculta el mensaje de éxito.
	 */
	function cerrarAviso () {

		setMensajeExito ("");

	}

	/**
	 * Descarga el CSV con todos los gastos activos y lo guarda como «gastos.csv».
	 * Si falla, muestra un mensaje encima de la tabla.
	 */
	async function exportarCsv () {

		setMensajeError ("");

		try {

			const archivo = await descargarCsv ();
			const url = URL.createObjectURL (archivo);
			const enlace = document.createElement ("a");
			enlace.href = url;
			enlace.download = "gastos.csv";
			enlace.click ();
			URL.revokeObjectURL (url);

		} catch (e) {

			if (e.response === undefined) {

				setMensajeError ("No se puede conectar con el servidor. Inténtalo más tarde.");

			} else {

				setMensajeError ("No se han podido exportar los gastos. Inténtalo más tarde.");

			}

		}

	}

	/**
	 * Crea la opción del desplegable de una categoría.
	 *
	 * @param {Object} c categoría de la lista
	 * @returns {JSX.Element} opción de la categoría
	 */
	function crearOpcion (c) {

		return <MenuItem key={c.id} value={c.id}>{c.nombre}</MenuItem>;

	}

	/**
	 * Crea la fila de la tabla de un gasto.
	 *
	 * @param {Object} g gasto de la lista
	 * @returns {JSX.Element} fila del gasto
	 */
	function crearFila (g) {

		return <FilaGasto key={g.id} gasto={g} alEditar={abrirEdicion} alBorrar={abrirConfirmacion} />;

	}

	const hayFiltros = categoriaId !== "" || texto !== "";
	const textoSinGastos = hayFiltros ? "Ningún gasto cumple los filtros." : "Aún no tienes gastos. Pulsa «Nuevo gasto» para añadir el primero.";
	let contenidoLista;

	if (cargando) {

		contenidoLista = (
			<Box sx={{display: "flex", justifyContent: "center", p: 3}}>
				<CircularProgress aria-label="Cargando gastos" />
			</Box>
		);

	} else if (listaGastos.length === 0 && mensajeError !== "") {

		contenidoLista = null;

	} else if (listaGastos.length === 0) {

		contenidoLista = <Typography>{textoSinGastos}</Typography>;

	} else {

		contenidoLista = (
			<TableContainer component={Paper}>
				<Table size="small">
					<TableHead>
						<TableRow>
							<TableCell>Fecha</TableCell>
							<TableCell>Nombre</TableCell>
							<TableCell>Categoría</TableCell>
							<TableCell>Método de pago</TableCell>
							<TableCell align="right">Importe</TableCell>
							<TableCell align="right">Acciones</TableCell>
						</TableRow>
					</TableHead>
					<TableBody>
						{listaGastos.map (crearFila)}
					</TableBody>
				</Table>
			</TableContainer>
		);

	}

	return (
		<>
			<Stack direction="row" spacing={2} useFlexGap sx={{mb: 2, alignItems: "center", flexWrap: "wrap"}}>
				<Typography variant="h5">Gastos</Typography>
				<Button variant="contained" onClick={abrirNuevoGasto}>Nuevo gasto</Button>
				<Button variant="outlined" onClick={exportarCsv}>Exportar CSV</Button>
			</Stack>
			<Stack direction={{xs: "column", sm: "row"}} spacing={2} sx={{mb: 2}}>
				<TextField select label="Categoría" value={categoriaId} onChange={cambiarCategoria} sx={{minWidth: 200}}>
					<MenuItem value="">Todas</MenuItem>
					{listaCategorias.map (crearOpcion)}
				</TextField>
				<TextField label="Buscar" value={texto} onChange={cambiarTexto} />
				<Button variant="outlined" onClick={limpiarFiltros}>Limpiar filtros</Button>
			</Stack>
			{mensajeError !== "" && <Alert severity="error" sx={{mb: 2}}>{mensajeError}</Alert>}
			{contenidoLista}
			{formularioAbierto && (
				<FormularioGasto gasto={gastoEditado} listaCategorias={listaCategorias}
					alCerrar={cerrarFormulario} alGuardar={terminarGuardado} />
			)}
			{gastoABorrar !== null && (
				<Dialog open={true} onClose={cancelarBorrado}>
					<DialogTitle>Borrar gasto</DialogTitle>
					<DialogContent>
						{errorBorrado !== "" && <Alert severity="error" sx={{mb: 2}}>{errorBorrado}</Alert>}
						<DialogContentText>
							¿Seguro que quieres borrar «{gastoABorrar.nombre}» ({formatearImporte (gastoABorrar.importe)})?
						</DialogContentText>
					</DialogContent>
					<DialogActions>
						<Button onClick={cancelarBorrado}>Cancelar</Button>
						<Button variant="contained" color="error" onClick={confirmarBorrado}>Borrar</Button>
					</DialogActions>
				</Dialog>
			)}
			<Snackbar open={mensajeExito !== ""} autoHideDuration={3000} onClose={cerrarAviso}>
				<Alert severity="success" variant="filled" onClose={cerrarAviso}>{mensajeExito}</Alert>
			</Snackbar>
		</>
	);

}

export default GastosPage;
