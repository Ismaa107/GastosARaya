import AccesoPage from "./pages/AccesoPage.jsx";
import AuthContext from "./context/AuthContext.js";
import BarraSuperior from "./components/BarraSuperior.jsx";
import GastosPage from "./pages/GastosPage.jsx";
import ResumenPage from "./pages/ResumenPage.jsx";

import {Container, CssBaseline, ThemeProvider, createTheme} from "@mui/material";
import {useContext, useState} from "react";

const CLAVE_TEMA = "tema";

// useContext: lee el valor que publica el Provider del contexto (aquí, la sesión).
// createTheme: crea el tema de Material UI; con mode "dark", todos los componentes pasan a colores oscuros.
// ThemeProvider: aplica ese tema a todo lo que envuelve.
// CssBaseline: quita los márgenes del navegador y pone el color de fondo del tema.
// <> ... </>: agrupa varios elementos sin añadir ninguna etiqueta a la página.
/**
 * Componente principal: aplica el tema y muestra la pantalla de acceso si no hay sesión,
 * o la barra superior con la pestaña elegida si la hay.
 */
function App () {

	const sesion = useContext (AuthContext);
	const [temaOscuro, setTemaOscuro] = useState (localStorage.getItem (CLAVE_TEMA) === "oscuro");
	const [pestana, setPestana] = useState ("resumen");

	/**
	 * Cambia entre el tema claro y el oscuro y guarda la elección en el navegador.
	 */
	function cambiarTema () {

		const nuevoTemaOscuro = !temaOscuro;
		localStorage.setItem (CLAVE_TEMA, nuevoTemaOscuro ? "oscuro" : "claro");
		setTemaOscuro (nuevoTemaOscuro);

	}

	const tema = createTheme ({palette: {mode: temaOscuro ? "dark" : "light"}});
	const contenidoPestana = pestana === "resumen" ? <ResumenPage /> : <GastosPage />;
	let pantalla;

	if (sesion.token) {

		pantalla = (
			<>
				<BarraSuperior pestana={pestana} alCambiarPestana={setPestana}
					temaOscuro={temaOscuro} alCambiarTema={cambiarTema} />
				<Container sx={{py: 3}}>
					{contenidoPestana}
				</Container>
			</>
		);

	} else {

		pantalla = <AccesoPage />;

	}

	return (
		<ThemeProvider theme={tema}>
			<CssBaseline />
			{pantalla}
		</ThemeProvider>
	);

}

export default App;
