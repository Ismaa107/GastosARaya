import AuthContext from "../context/AuthContext.js";

import {AppBar, Box, IconButton, Tab, Tabs, Toolbar, Typography} from "@mui/material";
import DarkModeIcon from "@mui/icons-material/DarkMode";
import LightModeIcon from "@mui/icons-material/LightMode";
import LogoutIcon from "@mui/icons-material/Logout";
import SavingsIcon from "@mui/icons-material/Savings";
import {useContext} from "react";

// AppBar y Toolbar: la barra superior de Material UI y la fila que coloca su contenido en horizontal.
// Tabs y Tab: pestañas; "value" indica cuál está marcada y onChange avisa al pulsar otra.
// display: {xs: "none", sm: "block"}: oculto en el móvil y visible a partir de 600 px de ancho.
// aria-label: texto que leen los lectores de pantalla en los botones que solo tienen icono.
/**
 * Barra superior de la aplicación: nombre, pestañas, usuario, cambio de tema y cierre de sesión.
 *
 * @param {Object} props propiedades del componente
 * @param {string} props.pestana pestaña marcada ("resumen" o "gastos")
 * @param {Function} props.alCambiarPestana función que recibe la pestaña elegida
 * @param {boolean} props.temaOscuro indica si está activo el tema oscuro
 * @param {Function} props.alCambiarTema función que cambia entre el tema claro y el oscuro
 */
function BarraSuperior (props) {

	const sesion = useContext (AuthContext);

	/**
	 * Avisa a App de la pestaña que se ha pulsado.
	 *
	 * @param {Object} evento evento del clic
	 * @param {string} valor pestaña pulsada
	 */
	function cambiarPestana (evento, valor) {

		props.alCambiarPestana (valor);

	}

	const iconoTema = props.temaOscuro ? <LightModeIcon /> : <DarkModeIcon />;
	const textoTema = props.temaOscuro ? "Cambiar a tema claro" : "Cambiar a tema oscuro";

	return (
		<AppBar position="static">
			<Toolbar>
				<SavingsIcon sx={{mr: 1}} />
				<Typography variant="h6" sx={{mr: 2, display: {xs: "none", sm: "block"}}}>Gastos a Raya</Typography>
				<Tabs value={props.pestana} onChange={cambiarPestana} textColor="inherit" indicatorColor="secondary">
					<Tab label="Resumen" value="resumen" />
					<Tab label="Gastos" value="gastos" />
				</Tabs>
				<Box sx={{flexGrow: 1}} />
				<Typography sx={{mr: 1, display: {xs: "none", sm: "block"}}}>{sesion.nombre}</Typography>
				<IconButton color="inherit" onClick={props.alCambiarTema} aria-label={textoTema}>
					{iconoTema}
				</IconButton>
				<IconButton color="inherit" onClick={sesion.cerrarSesion} aria-label="Cerrar sesión">
					<LogoutIcon />
				</IconButton>
			</Toolbar>
		</AppBar>
	);

}

export default BarraSuperior;
