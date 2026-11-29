package com.isma.gastosaraya.mapper;

import com.isma.gastosaraya.dto.GastoRequest;
import com.isma.gastosaraya.dto.GastoResponse;
import com.isma.gastosaraya.model.Categoria;
import com.isma.gastosaraya.model.Gasto;
import com.isma.gastosaraya.model.Usuario;

import org.springframework.stereotype.Component;

/**
 * Convierte entre la entidad Gasto y sus DTOs, campo a campo (mapeo manual).
 */
@Component
public class GastoMapper {

	/**
	 * Crea un gasto nuevo a partir de los datos recibidos.
	 * El usuario y la categoría los busca antes el servicio,
	 * que es quien consulta la base de datos.
	 *
	 * @param request datos del gasto enviados por el cliente
	 * @param usuario usuario propietario del gasto
	 * @param categoria categoría elegida
	 * @return gasto nuevo, todavía sin guardar
	 */
	public Gasto convertirAEntidad (GastoRequest request, Usuario usuario, Categoria categoria) {

		Gasto gasto = new Gasto ();
		gasto.setUsuario (usuario);
		actualizarEntidad (gasto, request, categoria);

		return gasto;

	}

	/**
	 * Copia en un gasto los datos recibidos. Se usa al crear y al editar.
	 * No cambia el id, el usuario ni el campo eliminado, que nunca llegan del cliente.
	 *
	 * @param gasto gasto que se va a rellenar o modificar
	 * @param request datos del gasto enviados por el cliente
	 * @param categoria categoría elegida
	 */
	public void actualizarEntidad (Gasto gasto, GastoRequest request, Categoria categoria) {

		gasto.setNombre (request.getNombre ());
		gasto.setImporte (request.getImporte ());
		gasto.setFecha (request.getFecha ());
		gasto.setCategoria (categoria);
		gasto.setMetodoPago (request.getMetodoPago ());
		gasto.setDescripcion (request.getDescripcion ());

	}

	/**
	 * Convierte un gasto en el DTO que se devuelve al cliente,
	 * con el texto visible de su categoría y de su método de pago.
	 * Operador ternario para comprobar si el metodoPago del gasto es
	 * diferente a null, para obtener el nombre o dejar null caso de que no.
	 *
	 * @param gasto gasto leído de la base de datos
	 * @return datos del gasto para la respuesta
	 */
	public GastoResponse convertirAResponse (Gasto gasto) {

		GastoResponse response = new GastoResponse ();
		response.setId (gasto.getId ());
		response.setNombre (gasto.getNombre ());
		response.setImporte (gasto.getImporte ());
		response.setFecha (gasto.getFecha ());
		response.setCategoriaId (gasto.getCategoria ().getId ());
		response.setCategoriaNombre (gasto.getCategoria ().getNombre ());
		response.setMetodoPago (gasto.getMetodoPago ());
		response.setMetodoPagoNombre (gasto.getMetodoPago () != null ? gasto.getMetodoPago ().getNombre () : null);
		response.setDescripcion (gasto.getDescripcion ());

		return response;

	}

}
