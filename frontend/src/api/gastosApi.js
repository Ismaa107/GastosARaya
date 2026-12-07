import axiosClient from "./axiosClient.js";

// params: axios añade estos valores a la URL (/gastos?categoriaId=5&texto=compra).
// Los que valen null no se envían, y la API los toma como «sin filtro».
/**
 * Pide al backend los gastos activos del usuario que cumplen los filtros, del más reciente al más antiguo.
 *
 * @param {number|null} categoriaId categoría por la que filtrar, o null para todas
 * @param {string|null} texto texto que se busca en el nombre y la descripción, o null para no buscar
 * @returns {Promise<Array>} lista de gastos
 */
export async function obtenerGastos (categoriaId, texto) {

	const parametros = {categoriaId: categoriaId, texto: texto};
	const respuesta = await axiosClient.get ("/gastos", {params: parametros});
	return respuesta.data;

}

/**
 * Crea un gasto nuevo.
 *
 * @param {Object} datos nombre, importe, fecha, categoriaId, metodoPago y descripcion
 * @returns {Promise<Object>} gasto creado
 */
export async function crearGasto (datos) {

	const respuesta = await axiosClient.post ("/gastos", datos);
	return respuesta.data;

}

/**
 * Guarda los cambios de un gasto existente.
 *
 * @param {number} id identificador del gasto
 * @param {Object} datos nombre, importe, fecha, categoriaId, metodoPago y descripcion
 * @returns {Promise<Object>} gasto actualizado
 */
export async function editarGasto (id, datos) {

	const respuesta = await axiosClient.put ("/gastos/" + id, datos);
	return respuesta.data;

}

/**
 * Borra un gasto. El backend no lo elimina de la base de datos: lo marca como eliminado.
 *
 * @param {number} id identificador del gasto
 */
export async function borrarGasto (id) {

	await axiosClient.delete ("/gastos/" + id);

}

// responseType "blob": la respuesta se recibe como un archivo (sus bytes tal cual), no como JSON.
/**
 * Descarga el CSV con todos los gastos activos del usuario.
 *
 * @returns {Promise<Blob>} archivo CSV
 */
export async function descargarCsv () {

	const respuesta = await axiosClient.get ("/gastos/exportar/csv", {responseType: "blob"});
	return respuesta.data;

}
