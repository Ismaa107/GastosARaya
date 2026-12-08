package com.isma.gastosaraya.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @AutoConfigureMockMvc: prepara MockMvc, que simula peticiones HTTP sin abrir ningún puerto.
// Cada petición pasa por filtro JWT, controlador, servicio y base de datos.
// @ActiveProfiles: local aporta la contraseña y la clave JWT y test cambia la URL a la base de datos test.
// @Transactional: en una prueba, al terminar cada test se hace rollback.
// .perform () lanza la petición, .andExpect () comprueba la respuesta y jsonPath ("$.campo") lee un campo del JSON.
/**
 * Pruebas de integración y de autorización de la API, con la aplicación completa y la base de datos de pruebas.
 * Comprueban el recorrido principal, que una cuenta no puede ver, editar ni borrar los gastos de otra
 * y que los datos no válidos se rechazan con mensajes en español.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles ({"local", "test"})
@Transactional
public class ApiIntegracionTest {

	private static final String CONTRASENA = "Prueba1234";
	private static final String CUERPO_GASTO = """
												{"nombre": "Gasto de A",
												"importe": 25.50,
												"fecha": "2026-11-15",
												"categoriaId": 1}""";
	private static final String CUERPO_GASTO_DE_B = """
												{"nombre": "Cambiado por B",
												"importe": 99.99,
												"fecha": "2026-11-15",
												"categoriaId": 1}""";

	private final MockMvc mockMvc;

	// @Autowired en el constructor: en las pruebas, la clase la crea JUnit y no Spring,
	// por lo que hay que indicar que Spring tiene que pasarle las dependencias.
	/**
	 * Crea la prueba con MockMvc, que Spring inyecta.
	 *
	 * @param mockMvc simulador de peticiones HTTP
	 */
	@Autowired
	ApiIntegracionTest (MockMvc mockMvc) {

		this.mockMvc = mockMvc;

	}

	/**
	 * Recorrido completo: registro, inicio de sesión, crear un gasto y listarlo.
	 * El email se guarda en minúsculas y la respuesta del registro no trae la contraseña.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeRegistrarIniciarSesionCrearYListarGastos () throws Exception {

		mockMvc.perform (post ("/api/auth/registro")
							 .contentType (MediaType.APPLICATION_JSON)
							 .content (crearCuerpoRegistro ("Ana", "ANA@Example.com")))
				.andExpect (status ().isCreated ())
				.andExpect (jsonPath ("$.email").value ("ana@example.com"))
				.andExpect (jsonPath ("$.contrasena").doesNotExist ());

		String token = iniciarSesion ("ana@example.com");

		mockMvc.perform (post ("/api/gastos")
							 .header ("Authorization", "Bearer " + token)
							 .contentType (MediaType.APPLICATION_JSON)
							 .content (CUERPO_GASTO))
				.andExpect (status ().isCreated ())
				.andExpect (jsonPath ("$.id").exists ());

		mockMvc.perform (get ("/api/gastos")
							 .header ("Authorization", "Bearer " + token))
				.andExpect (status ().isOk ())
				.andExpect (jsonPath ("$.length()").value (1))
				.andExpect (jsonPath ("$[0].nombre").value ("Gasto de A"));

	}

	/**
	 * Sin token, la API responde 401 con el formato común de errores.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder401SinToken () throws Exception {

		mockMvc.perform (get ("/api/gastos"))
				.andExpect (status ().isUnauthorized ())
				.andExpect (jsonPath ("$.mensaje").value ("Inicia sesión para continuar."));

	}

	/**
	 * Con un token alterado, la firma ya no coincide, así que la API responde 401.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder401ConTokenAlterado () throws Exception {

		String token = crearUsuarioYObtenerToken ("Ana", "ana@example.com");

		mockMvc.perform (get ("/api/gastos")
							 .header ("Authorization", "Bearer " + token + "x"))
				.andExpect (status ().isUnauthorized ());

	}

	/**
	 * Un usuario no ve en su listado los gastos de otro.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeListarSoloLosGastosPropios () throws Exception {

		String tokenA = crearUsuarioYObtenerToken ("Ana", "ana@example.com");
		crearGasto (tokenA);

		String tokenB = crearUsuarioYObtenerToken ("Benito", "benito@example.com");

		mockMvc.perform (get ("/api/gastos")
							 .header ("Authorization", "Bearer " + tokenB))
				.andExpect (status ().isOk ())
				.andExpect (jsonPath ("$.length()").value (0));

	}

	/**
	 * Si B pide un gasto de A, recibe 404, igual que si no existiera.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder404SiOtroUsuarioPideElGasto () throws Exception {

		String tokenA = crearUsuarioYObtenerToken ("Ana", "ana@example.com");
		Long gastoId = crearGasto (tokenA);

		String tokenB = crearUsuarioYObtenerToken ("Benito", "benito@example.com");

		mockMvc.perform (get ("/api/gastos/" + gastoId)
							 .header ("Authorization", "Bearer " + tokenB))
				.andExpect (status ().isNotFound ());

	}

	/**
	 * Si B intenta editar un gasto de A, recibe 404 y el gasto de A no cambia.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder404SiOtroUsuarioEditaElGastoYNoCambiarlo () throws Exception {

		String tokenA = crearUsuarioYObtenerToken ("Ana", "ana@example.com");
		Long gastoId = crearGasto (tokenA);

		String tokenB = crearUsuarioYObtenerToken ("Benito", "benito@example.com");

		mockMvc.perform (put ("/api/gastos/" + gastoId)
							 .header ("Authorization", "Bearer " + tokenB)
							 .contentType (MediaType.APPLICATION_JSON).content (CUERPO_GASTO_DE_B))
				.andExpect (status ().isNotFound ());

		comprobarGastoSinCambios (gastoId, tokenA);

	}

	/**
	 * Si B intenta borrar un gasto de A, recibe 404 y el gasto de A sigue existiendo.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder404SiOtroUsuarioBorraElGastoYNoBorrarlo () throws Exception {

		String tokenA = crearUsuarioYObtenerToken ("Ana", "ana@example.com");
		Long gastoId = crearGasto (tokenA);

		String tokenB = crearUsuarioYObtenerToken ("Benito", "benito@example.com");

		mockMvc.perform (delete ("/api/gastos/" + gastoId)
							 .header ("Authorization", "Bearer " + tokenB))
				.andExpect (status ().isNotFound ());

		comprobarGastoSinCambios (gastoId, tokenA);

	}

	/**
	 * Un importe negativo se rechaza con 400 y el mensaje del campo.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder400SiImporteEsNegativo () throws Exception {

		String token = crearUsuarioYObtenerToken ("Ana", "ana@example.com");

		mockMvc.perform (post ("/api/gastos")
							 .header ("Authorization", "Bearer " + token)
							 .contentType (MediaType.APPLICATION_JSON)
							 .content ("""
									   {"nombre": "Gasto",
									   "importe": -5,
									   "fecha": "2026-11-15",
									   "categoriaId": 1}"""))
				.andExpect (status ().isBadRequest ())
				.andExpect (jsonPath ("$.errores.importe").value ("El importe debe ser mayor que 0."));

	}

	/**
	 * Un gasto sin importe se rechaza con 400 y el mensaje del campo en español.
	 *
	 * @throws Exception si falla la petición
	 */
	@Test
	void debeResponder400SiImporteEstaVacio () throws Exception {

		String token = crearUsuarioYObtenerToken ("Ana", "ana@example.com");

		mockMvc.perform (post ("/api/gastos")
							 .header ("Authorization", "Bearer " + token)
							 .contentType (MediaType.APPLICATION_JSON)
							 .content ("""
									   {"nombre": "Gasto",
									   "fecha": "2026-11-15",
									   "categoriaId": 1}"""))
			.andExpect (status ().isBadRequest ())
			.andExpect (jsonPath ("$.errores.importe").value ("Introduce el importe."));

	}

	/**
	 * Registra un usuario con la contraseña de prueba e inicia sesión con él.
	 *
	 * @param nombre nombre del usuario
	 * @param email email del usuario
	 * @return token JWT del usuario
	 * @throws Exception si falla alguna petición
	 */
	private String crearUsuarioYObtenerToken (String nombre, String email) throws Exception {

		mockMvc.perform (post ("/api/auth/registro")
							 .contentType (MediaType.APPLICATION_JSON)
							 .content (crearCuerpoRegistro (nombre, email)))
				.andExpect (status ().isCreated ());

		return iniciarSesion (email);

	}

	// JsonPath.read: lee un campo de un texto JSON (aquí, el token de la respuesta del login).
	/**
	 * Inicia sesión con la contraseña de prueba y devuelve el token.
	 *
	 * @param email email del usuario
	 * @return token JWT del usuario
	 * @throws Exception si falla la petición
	 */
	private String iniciarSesion (String email) throws Exception {

		String cuerpoLogin = """
							{"email": "%s",
							"contrasena": "%s"}"""
							.formatted (email, CONTRASENA);

		MvcResult resultado = mockMvc.perform (post ("/api/auth/login")
												   .contentType (MediaType.APPLICATION_JSON)
												   .content (cuerpoLogin))
										.andExpect (status ().isOk ())
										.andReturn ();

		return JsonPath.read (resultado.getResponse ().getContentAsString (), "$.token");

	}

	/**
	 * Crea el gasto de prueba de A y devuelve su id.
	 *
	 * @param token token del usuario que crea el gasto
	 * @return id del gasto creado
	 * @throws Exception si falla la petición
	 */
	private Long crearGasto (String token) throws Exception {

		MvcResult resultado = mockMvc.perform (post ("/api/gastos")
												   .header ("Authorization", "Bearer " + token)
												   .contentType (MediaType.APPLICATION_JSON)
												   .content (CUERPO_GASTO))
										.andExpect (status ().isCreated ())
										.andReturn ();

		Number id = JsonPath.read (resultado.getResponse ().getContentAsString (), "$.id");

		return id.longValue ();

	}

	/**
	 * Comprueba que el gasto de A sigue existiendo con sus datos originales.
	 *
	 * @param gastoId id del gasto
	 * @param token token de su dueño
	 * @throws Exception si falla la petición
	 */
	private void comprobarGastoSinCambios (Long gastoId, String token) throws Exception {

		mockMvc.perform (get ("/api/gastos/" + gastoId)
							 .header ("Authorization", "Bearer " + token))
				.andExpect (status ().isOk ())
				.andExpect (jsonPath ("$.nombre").value ("Gasto de A"))
				.andExpect (jsonPath ("$.importe").value (25.5));

	}

	/**
	 * Crea el JSON del registro con la contraseña de prueba.
	 *
	 * @param nombre nombre del usuario
	 * @param email email del usuario
	 * @return cuerpo de la petición de registro
	 */
	private String crearCuerpoRegistro (String nombre, String email) {

		return """
				{"nombre": "%s",
				"email": "%s",
				"contrasena": "%s"}"""
				.formatted (nombre, email, CONTRASENA);

	}

}
