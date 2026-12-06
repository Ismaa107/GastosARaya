package com.isma.gastosaraya.service;

import com.isma.gastosaraya.dto.GastoRequest;
import com.isma.gastosaraya.dto.GastoResponse;
import com.isma.gastosaraya.exception.RecursoNoEncontradoException;
import com.isma.gastosaraya.mapper.GastoMapper;
import com.isma.gastosaraya.model.Categoria;
import com.isma.gastosaraya.model.Gasto;
import com.isma.gastosaraya.model.Usuario;
import com.isma.gastosaraya.repository.CategoriaRepository;
import com.isma.gastosaraya.repository.GastoRepository;
import com.isma.gastosaraya.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Contiene la lógica de negocio de los gastos.
 * Todas las operaciones reciben el usuario y solo actúan sobre sus gastos no eliminados.
 */
@Service
public class GastoService {

	// BOM: tres bytes al principio del archivo que indican que está en UTF-8.
	private static final String BOM = "\uFEFF";
	private static final String SEPARADOR = ";";
	private static final String SALTO_LINEA = "\r\n";
	private static final String CABECERA_CSV = "Fecha;Nombre;Categoría;Importe;Método de pago;Descripción";
	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern ("dd/MM/yyyy");

	private final GastoRepository gastoRepository;
	private final CategoriaRepository categoriaRepository;
	private final UsuarioRepository usuarioRepository;
	private final GastoMapper gastoMapper;

	/**
	 * Crea el servicio con sus dependencias, que Spring inyecta automáticamente.
	 *
	 * @param gastoRepository acceso a los gastos en la base de datos
	 * @param categoriaRepository acceso a las categorías en la base de datos
	 * @param usuarioRepository acceso a los usuarios en la base de datos
	 * @param mapper conversor entre entidades y DTOs
	 */
	public GastoService (GastoRepository gastoRepository, CategoriaRepository categoriaRepository,
						 UsuarioRepository usuarioRepository, GastoMapper mapper) {

		this.gastoRepository = gastoRepository;
		this.categoriaRepository = categoriaRepository;
		this.usuarioRepository = usuarioRepository;
		this.gastoMapper = mapper;

	}

	/**
	 * Obtiene los gastos no eliminados de un usuario que cumplen los filtros, del más reciente al más antiguo.
	 * Los filtros que llegan a null no se aplican.
	 *
	 * @param fechaDesde fecha mínima (incluida) o null
	 * @param fechaHasta fecha máxima (incluida) o null
	 * @param categoriaId id de la categoría o null
	 * @param texto texto que se busca en el nombre y la descripción, sin distinguir mayúsculas, o null
	 * @param usuarioId id del usuario
	 * @return lista de gastos en formato de respuesta
	 */
	public List <GastoResponse> listarGastos (LocalDate fechaDesde, LocalDate fechaHasta, Long categoriaId, String texto, Long usuarioId) {

		String patron = crearPatronBusqueda (texto);
		List <Gasto> listaGastos = gastoRepository.findByFiltros (usuarioId, fechaDesde, fechaHasta, categoriaId, patron);
		List <GastoResponse> listaRespuestas = new ArrayList <> ();

		for (Gasto g : listaGastos) {

			listaRespuestas.add (gastoMapper.convertirAResponse (g));

		}

		return listaRespuestas;

	}

	/**
	 * Obtiene un gasto del usuario.
	 *
	 * @param id id del gasto
	 * @param usuarioId id del usuario propietario
	 * @return gasto en formato de respuesta
	 * @throws RecursoNoEncontradoException si el gasto no existe, está eliminado o es de otro usuario
	 */
	public GastoResponse obtenerGasto (Long id, Long usuarioId) {

		Gasto gasto = buscarGastoDelUsuario (id, usuarioId);

		return gastoMapper.convertirAResponse (gasto);

	}

	// @Transactional: todo el método es una sola operación en la base de datos,
	// si algo falla a mitad, no se guarda nada.
	// save: hace el insert y devuelve el gasto con el id que ha generado PostgreSQL.
	/**
	 * Crea un gasto nuevo para el usuario.
	 *
	 * @param request datos del gasto enviados por el cliente
	 * @param usuarioId id del usuario propietario
	 * @return gasto creado, con su id, en formato de respuesta
	 * @throws RecursoNoEncontradoException si no existe el usuario o la categoría
	 */
	@Transactional
	public GastoResponse crearGasto (GastoRequest request, Long usuarioId) {

		Usuario usuario = buscarUsuario (usuarioId);
		Categoria categoria = buscarCategoria (request.getCategoriaId ());
		Gasto gasto = gastoMapper.convertirAEntidad (request, usuario, categoria);
		Gasto gastoGuardado = gastoRepository.save (gasto);

		return gastoMapper.convertirAResponse (gastoGuardado);

	}

	// Sin save: el gasto se ha leído dentro de la transacción, así que Hibernate
	// detecta los cambios de los setters y hace el update al terminar el método.
	/**
	 * Modifica un gasto del usuario con los datos recibidos.
	 *
	 * @param id id del gasto
	 * @param request datos nuevos del gasto
	 * @param usuarioId id del usuario propietario
	 * @return gasto modificado en formato de respuesta
	 * @throws RecursoNoEncontradoException si no existe el gasto o la categoría
	 */
	@Transactional
	public GastoResponse editarGasto (Long id, GastoRequest request, Long usuarioId) {

		Gasto gasto = buscarGastoDelUsuario (id, usuarioId);
		Categoria categoria = buscarCategoria (request.getCategoriaId ());
		gastoMapper.actualizarEntidad (gasto, request, categoria);

		return gastoMapper.convertirAResponse (gasto);

	}

	/**
	 * Marca un gasto como eliminado sin borrarlo de la base de datos (borrado lógico).
	 *
	 * @param id id del gasto
	 * @param usuarioId id del usuario propietario
	 * @throws RecursoNoEncontradoException si el gasto no existe, ya está eliminado o es de otro usuario
	 */
	@Transactional
	public void eliminarGasto (Long id, Long usuarioId) {

		Gasto gasto = buscarGastoDelUsuario (id, usuarioId);
		gasto.setEliminado (true);

	}

	// StringBuilder: va juntando el texto del archivo sin crear un String nuevo en cada línea.
	/**
	 * Crea un archivo CSV con todos los gastos activos del usuario del más reciente al más antiguo
	 * preparado para abrirlo en Excel con separador ";" y UTF-8 con BOM.
	 *
	 * @param usuarioId id del usuario
	 * @return contenido del archivo CSV en bytes
	 */
	public byte [] exportarGastosCsv (Long usuarioId) {

		List <Gasto> listaGastos = gastoRepository.findByFiltros (usuarioId, null, null, null, null);

		StringBuilder sb = new StringBuilder ();
		sb.append (BOM);
		sb.append (CABECERA_CSV);
		sb.append (SALTO_LINEA);

		for (Gasto g : listaGastos) {

			sb.append (crearLineaCsv (g));

		}

		return sb.toString ().getBytes (StandardCharsets.UTF_8);

	}

	/**
	 * Busca un gasto activo del usuario o lanza una excepción si no existe.
	 *
	 * @param id id del gasto
	 * @param usuarioId id del usuario propietario
	 * @return gasto encontrado
	 * @throws RecursoNoEncontradoException si el gasto no existe, está eliminado o es de otro usuario
	 */
	private Gasto buscarGastoDelUsuario (Long id, Long usuarioId) {

		Gasto gasto = gastoRepository.findByIdAndUsuarioIdAndEliminadoFalse (id, usuarioId).orElse (null);

		if (gasto == null) {

			throw new RecursoNoEncontradoException ("No existe el gasto con el id %d.".formatted (id));

		}

		return gasto;

	}

	/**
	 * Busca una categoría por su id o lanza una excepción si no existe.
	 *
	 * @param categoriaId id de la categoría
	 * @return categoría encontrada
	 * @throws RecursoNoEncontradoException si la categoría no existe
	 */
	private Categoria buscarCategoria (Long categoriaId) {

		Categoria categoria = categoriaRepository.findById (categoriaId).orElse (null);

		if (categoria == null) {

			throw new RecursoNoEncontradoException ("No existe la categoría con el id %d.".formatted (categoriaId));

		}

		return categoria;

	}

	/**
	 * Busca un usuario por su id o lanza una excepción si no existe.
	 *
	 * @param usuarioId id del usuario
	 * @return usuario encontrado
	 * @throws RecursoNoEncontradoException si el usuario no existe
	 */
	private Usuario buscarUsuario (Long usuarioId) {

		Usuario usuario = usuarioRepository.findById (usuarioId).orElse (null);

		if (usuario == null) {

			throw new RecursoNoEncontradoException ("No existe el usuario con el id %d.".formatted (usuarioId));

		}

		return usuario;

	}

	private String crearPatronBusqueda (String texto) {

		String patron = null;

		if (texto != null && !texto.isBlank ()) {

			patron = "%" + texto.trim ().toLowerCase () + "%";

		}

		return patron;

	}

	/**
	 * Crea la línea del CSV de un gasto: fecha, nombre, categoría, importe, método de pago y descripción.
	 *
	 * @param gasto gasto que se escribe
	 * @return línea del CSV terminada con salto de línea
	 */
	private String crearLineaCsv (Gasto gasto) {

		String importe = gasto.getImporte ().toPlainString ().replace (".", ",");
		String metodoPago = gasto.getMetodoPago () != null ? gasto.getMetodoPago ().getNombre () : "";
		String descripcion = gasto.getDescripcion () != null ? gasto.getDescripcion () : "";

		return gasto.getFecha ().format (FORMATO_FECHA) + SEPARADOR + escaparCampo (gasto.getNombre ()) + SEPARADOR
				+ escaparCampo (gasto.getCategoria ().getNombre ()) + SEPARADOR + importe + SEPARADOR
				+ metodoPago + SEPARADOR + escaparCampo (descripcion) + SALTO_LINEA;

	}

	/**
	 * Prepara un texto para el CSV: si contiene el separador, comillas o saltos de línea,
	 * lo pone entre comillas y duplica las comillas que tenga dentro.
	 *
	 * @param texto texto del campo
	 * @return texto listo para el CSV
	 */
	private String escaparCampo (String texto) {

		String resultado = texto;

		if (texto.contains (SEPARADOR) || texto.contains ("\"") || texto.contains ("\n") || texto.contains ("\r")) {

			resultado = "\"" + texto.replace ("\"", "\"\"") + "\"";

		}

		return resultado;

	}

}
