import {formatearFecha, formatearImporte} from "../utils/formato.js";

import {IconButton, TableCell, TableRow} from "@mui/material";
import DeleteIcon from "@mui/icons-material/Delete";
import EditIcon from "@mui/icons-material/Edit";

// TableRow y TableCell: una fila de la tabla y cada una de sus celdas.
// align="right": alinea a la derecha, como se hace con los importes para comparar cifras.
/**
 * Fila de la tabla de gastos, con sus botones para editar y borrar.
 *
 * @param {Object} props propiedades del componente
 * @param {Object} props.gasto gasto que se muestra en la fila
 * @param {Function} props.alEditar función que recibe el gasto que se quiere editar
 * @param {Function} props.alBorrar función que recibe el gasto que se quiere borrar
 */
function FilaGasto (props) {

	/**
	 * Avisa a la página de que se quiere editar este gasto.
	 */
	function pedirEdicion () {

		props.alEditar (props.gasto);

	}

	/**
	 * Avisa a la página de que se quiere borrar este gasto.
	 */
	function pedirBorrado () {

		props.alBorrar (props.gasto);

	}

	return (
		<TableRow>
			<TableCell>{formatearFecha (props.gasto.fecha)}</TableCell>
			<TableCell>{props.gasto.nombre}</TableCell>
			<TableCell>{props.gasto.categoriaNombre}</TableCell>
			<TableCell>{props.gasto.metodoPagoNombre}</TableCell>
			<TableCell align="right">{formatearImporte (props.gasto.importe)}</TableCell>
			<TableCell align="right" sx={{whiteSpace: "nowrap"}}>
				<IconButton size="small" onClick={pedirEdicion} aria-label="Editar gasto">
					<EditIcon fontSize="small" />
				</IconButton>
				<IconButton size="small" onClick={pedirBorrado} aria-label="Borrar gasto">
					<DeleteIcon fontSize="small" />
				</IconButton>
			</TableCell>
		</TableRow>
	);

}

export default FilaGasto;
