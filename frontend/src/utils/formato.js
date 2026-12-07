// Intl.NumberFormat: formateador de números del navegador según el idioma y el país ("es-ES").
// Con style "currency" y currency "EUR" añade el símbolo € y deja siempre 2 decimales.
// useGrouping "always": pone el punto de miles también con 4 cifras (1.234,56 €).
// En español, por defecto, el punto no aparece hasta las 5 cifras (1234,56 €; 12.345,67 €).
// maximumFractionDigits: como mucho, ese número de decimales (85 se queda en «85» y 89.66 pasa a «89,66»).
const FORMATO_IMPORTE = new Intl.NumberFormat ("es-ES", {style: "currency", currency: "EUR", useGrouping: "always"});
const FORMATO_PORCENTAJE = new Intl.NumberFormat ("es-ES", {maximumFractionDigits: 2});

/**
 * Da formato español a un importe: 1234.5 pasa a ser «1.234,50 €».
 *
 * @param {number} importe importe tal como llega de la API
 * @returns {string} importe con coma decimal, punto de miles y símbolo del euro
 */
export function formatearImporte (importe) {

	return FORMATO_IMPORTE.format (importe);

}

/**
 * Da formato español a un porcentaje: 89.66 pasa a ser «89,66 %».
 *
 * @param {number} porcentaje porcentaje tal como llega de la API
 * @returns {string} porcentaje con coma decimal y el símbolo %
 */
export function formatearPorcentaje (porcentaje) {

	return FORMATO_PORCENTAJE.format (porcentaje) + " %";

}

// split: parte un texto por el separador indicado y devuelve un array con los trozos.
/**
 * Pasa una fecha de la API (aaaa-mm-dd) al formato español (dd/mm/aaaa).
 *
 * @param {string} fecha fecha tal como llega de la API, por ejemplo «2026-11-27»
 * @returns {string} fecha en formato dd/mm/aaaa, por ejemplo «27/11/2026»
 */
export function formatearFecha (fecha) {

	const partes = fecha.split ("-");
	return partes [2] + "/" + partes [1] + "/" + partes [0];

}

// new Date (): fecha y hora actuales del equipo. getMonth () cuenta los meses desde 0 (enero = 0), por eso se suma 1.
// padStart: rellena un texto por la izquierda hasta la longitud indicada ("7" pasa a ser "07").
/**
 * Devuelve la fecha de hoy en el formato de la API (aaaa-mm-dd), según el reloj del equipo.
 *
 * @returns {string} fecha de hoy, por ejemplo «2026-12-07»
 */
export function obtenerFechaHoy () {

	const fechaHoy = new Date ();
	const anio = fechaHoy.getFullYear ();
	const mes = String (fechaHoy.getMonth () + 1).padStart (2, "0");
	const dia = String (fechaHoy.getDate ()).padStart (2, "0");
	return anio + "-" + mes + "-" + dia;

}
