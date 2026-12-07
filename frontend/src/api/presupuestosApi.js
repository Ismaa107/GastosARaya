import axiosClient from "./axiosClient.js";

/**
 * Fija el presupuesto de un mes: lo crea si no existía o cambia su importe.
 *
 * @param {number} anio año del presupuesto
 * @param {number} mes mes del presupuesto (de 1 a 12)
 * @param {number|null} importe importe del presupuesto
 * @returns {Promise<Object>} estado del presupuesto del mes
 */
export async function fijarPresupuesto (anio, mes, importe) {

	const datos = {importe: importe};
	const respuesta = await axiosClient.put ("/presupuestos/" + anio + "/" + mes, datos);
	return respuesta.data;

}
