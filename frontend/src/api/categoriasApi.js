import axiosClient from "./axiosClient.js";

/**
 * Pide al backend las categorías fijas, en su orden de aparición («Otros» al final).
 *
 * @returns {Promise<Array>} lista de categorías (id y nombre)
 */
export async function obtenerCategorias () {

	const respuesta = await axiosClient.get ("/categorias");
	return respuesta.data;

}
