import {formatearImporte} from "../utils/formato.js";

import {Paper, Typography} from "@mui/material";
import {Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip} from "recharts";

const COLORES_CATEGORIAS = [
	"#4caf50", "#3f51b5", "#ff9800", "#e91e63", "#f44336",
	"#9c27b0", "#00bcd4", "#2196f3", "#795548", "#9e9e9e"
];

// COLORES_CATEGORIAS: un color por categoría, en el orden de sus id de la V2 (Alimentación es la 1 y Otros, la 10).
// Así cada categoría tiene siempre el mismo color, aunque cambie su posición en el gráfico.
// Recharts: librería de gráficos para React. ResponsiveContainer hace que el gráfico ocupe el ancho disponible.
// PieChart y Pie: gráfico circular. dataKey es el campo con el valor de cada sector y nameKey, el de su nombre.
// Cell: un sector del gráfico; se usa para darle su color.
// Tooltip: cuadro que aparece al pasar el ratón; formatter da formato al valor. Legend: la leyenda con los nombres.
/**
 * Gráfico circular con lo gastado en cada categoría durante el mes.
 *
 * @param {Object} props propiedades del componente
 * @param {Array} props.totalesPorCategoria totales del mes por categoría, de mayor a menor
 */
function GraficoCategorias (props) {

	/**
	 * Crea el sector del gráfico de una categoría con su color.
	 *
	 * @param {Object} t total de una categoría
	 * @returns {JSX.Element} sector de la categoría
	 */
	function crearSector (t) {

		return <Cell key={t.categoriaId} fill={COLORES_CATEGORIAS [t.categoriaId - 1]} />;

	}

	let contenido;

	if (props.totalesPorCategoria.length === 0) {

		contenido = <Typography>Aún no tienes gastos este mes.</Typography>;

	} else {

		contenido = (
			<ResponsiveContainer width="100%" height={300}>
				<PieChart>
					<Pie data={props.totalesPorCategoria} dataKey="total" nameKey="categoriaNombre" outerRadius="80%">
						{props.totalesPorCategoria.map (crearSector)}
					</Pie>
					<Tooltip formatter={formatearImporte} />
					<Legend />
				</PieChart>
			</ResponsiveContainer>
		);

	}

	return (
		<Paper sx={{p: 2}}>
			<Typography variant="h6" sx={{mb: 1}}>Gastos por categoría</Typography>
			{contenido}
		</Paper>
	);

}

export default GraficoCategorias;
