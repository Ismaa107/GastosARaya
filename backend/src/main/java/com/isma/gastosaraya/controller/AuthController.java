package com.isma.gastosaraya.controller;

import com.isma.gastosaraya.dto.RegistroRequest;
import com.isma.gastosaraya.dto.UsuarioResponse;
import com.isma.gastosaraya.service.AuthService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recibe las peticiones públicas de registro???y, desde el paso 5.4, de inicio de sesión???.
 */
@RestController
@RequestMapping ("/api/auth")
public class AuthController {

	private final AuthService authService;

	/**
	 * Crea el controlador con el servicio de autenticación.
	 *
	 * @param service servicio de registro e inicio de sesión
	 */
	public AuthController (AuthService service) {

		this.authService = service;

	}

	/**
	 * Crea una cuenta nueva.
	 *
	 * @param request datos del registro, validados con Bean Validation
	 * @return datos públicos del usuario creado (201)
	 */
	@PostMapping ("/registro")
	@ResponseStatus (HttpStatus.CREATED)
	public UsuarioResponse registrar (@Valid @RequestBody RegistroRequest request) {

		return authService.registrar (request);

	}

}
