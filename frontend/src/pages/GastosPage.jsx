import FilaGasto from "../components/FilaGasto.jsx";
import FormularioGasto from "../components/FormularioGasto.jsx";
import {borrarGasto, obtenerGastos} from "../api/gastosApi.js";
import {formatearImporte} from "../utils/formato.js";
import {obtenerCategorias} from "../api/categoriasApi.js";

import {Alert, Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle, MenuItem, Paper, Snackbar, Stack, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, TextField, Typography} from "@mui/material";
import {useEffect, useState} from "react";

// useEffect con [] al final: ejecuta su función una sola vez, después de dibujar la pantalla por primera vez
// (en desarrollo, dos veces por StrictMode). Aquí se usa para pedir las categorías al backend.
// useEffect con [categoriaId, texto, recargas]: se ejecuta al empezar y otra vez cada vez que cambia alguno de esos valores.
// recargas: contador que solo sirve para volver a pedir la lista; al sumarle 1, el efecto se ejecuta de nuevo.
// TextField con select: campo desplegable; cada opción es un MenuItem y "value" es lo que se guarda al elegirla.
// Stack con direction {xs: "column", sm: "row"}: en el móvil, los filtros van uno debajo de otro; desde 600 px, en fila.
// TableContainer con component={Paper}: caja con fondo y sombra para la tabla; si no cabe a lo ancho (móvil), se desplaza en horizontal.
// TableHead y TableBody: la fila de títulos y las filas de datos. size="small" hace las filas más bajas.
// key: React necesita un valor único en cada elemento de una lista para saber qué fila es cada una; se usa el id.
// DialogContentText: texto del contenido de un diálogo, con el estilo de Material UI.
// Snackbar: aviso pequeño que aparece abajo y desaparece solo después de autoHideDuration milisegundos.
/**
 * Pantalla Gastos: filtros, tabla con los gastos activos del usuario y diálogos para crear, editar y borrar.
 */
function GastosPage () {

	const [listaGastos, setListaGastos] = useState ([]);
	const [listaCategorias, setListaCategorias] = useState ([]);
	const [categoriaId, setCategoriaId] = useState ("");
	const [texto, setTexto] = useState ("");
	const [recargas, setRecargas] = useState (0);
	const [formularioAbierto, setFormularioAbierto] = useState (false);
	const [gastoEditado, setGastoEditado] = useState (null);
	const [gastoABorrar, setGastoABorrar] = useState (null);
	const [errorBorrado, setErrorBorrado] = useState ("");
	const [mensajeExito, setMensajeExito] = useState ("");

	useEffect (function cargarCategoriasAlEmpezar () {

		/**
		 * Pide las categorías al backend y las guarda en el estado.
		 */
		async function cargarCategorias () {

			const categorias = await obtenerCategorias ();
			setListaCategorias (categorias);

		}

		cargarCategorias ();

	}, []);

	useEffect (function cargarGastosConFiltros () {

		/**
		 * Pide al backend los gastos que cumplen los filtros y los guarda en el estado.
		 * Un filtro vacío se envía como null, es decir, sin filtro.
		 */
		async function cargarGastos () {

			const filtroCategoria = categoriaId === "" ? null : categoriaId;
			const filtroTexto = texto === "" ? null : texto;
			const gastos = await obtenerGastos (filtroCategoria, filtroTexto);
			setListaGastos (gastos);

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

			if (e.response === undefined) {

				setErrorBorrado ("No se puede conectar con el servidor. Inténtalo más tarde.");

			} else {

				setErrorBorrado (e.response.data.mensaje);

			}

		}

	}

	/**
	 * Oculta el mensaje de éxito.
	 */
	function cerrarAviso () {

		setMensajeExito ("");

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

	return (
		<>
			<Stack direction="row" spacing={2} sx={{mb: 2, alignItems: "center"}}>
				<Typography variant="h5">Gastos</Typography>
				<Button variant="contained" onClick={abrirNuevoGasto}>Nuevo gasto</Button>
			</Stack>
			<Stack direction={{xs: "column", sm: "row"}} spacing={2} sx={{mb: 2}}>
				<TextField select label="Categoría" value={categoriaId} onChange={cambiarCategoria} sx={{minWidth: 200}}>
					<MenuItem value="">Todas</MenuItem>
					{listaCategorias.map (crearOpcion)}
				</TextField>
				<TextField label="Buscar" value={texto} onChange={cambiarTexto} />
				<Button variant="outlined" onClick={limpiarFiltros}>Limpiar filtros</Button>
			</Stack>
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
