import App from "./App.jsx";
import AuthProvider from "./context/AuthProvider.jsx";

import {StrictMode} from "react";
import {createRoot} from "react-dom/client";

// createRoot: conecta React con el <div id="root"> de index.html. Desde ahí, React dibuja toda la aplicación.
// StrictMode: solo actúa en desarrollo. Avisa de errores habituales y por eso ejecuta los efectos dos veces.
const raiz = createRoot (document.getElementById ("root"));

raiz.render (
	<StrictMode>
		<AuthProvider>
			<App />
		</AuthProvider>
	</StrictMode>
);
