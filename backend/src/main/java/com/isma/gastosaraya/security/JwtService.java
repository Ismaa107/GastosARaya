package com.isma.gastosaraya.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

// @Value: Spring copia en el parámetro el valor de una propiedad de los .properties.
// SecretKey: la clave con la que se firma y se comprueba cada token (HMAC con SHA-256, "HS256").
/**
 * Crea y comprueba los tokens JWT con los que el usuario demuestra quién es en cada petición.
 */
@Service
public class JwtService {

	private final SecretKey clave;
	private final JwtParser parser;
	private final long duracionMs;

	/**
	 * Prepara la clave de firma y el lector de tokens a partir de la configuración.
	 *
	 * @param claveBase64 clave secreta en Base64, de al menos 32 bytes (propiedad jwt.clave)
	 * @param duracionMinutos minutos que vale un token (propiedad jwt.duracion-minutos)
	 */
	public JwtService (@Value ("${jwt.clave}") String claveBase64, @Value ("${jwt.duracion-minutos}") long duracionMinutos) {

		this.clave = Keys.hmacShaKeyFor (Decoders.BASE64.decode (claveBase64));
		this.duracionMs = duracionMinutos * 60 * 1000;

		JwtParserBuilder constructorParser = Jwts.parser ();
		constructorParser.verifyWith (clave);

		this.parser = constructorParser.build ();

	}

	/**
	 * Crea un token firmado con el email del usuario, la fecha de creación y la de caducidad.
	 *
	 * @param email email del usuario, que se guarda en el campo sub del token
	 * @return token JWT en texto (cabecera.contenido.firma)
	 */
	public String generarToken (String email) {

		Date fechaCreacion = new Date ();
		Date fechaCaducidad = new Date (fechaCreacion.getTime () + duracionMs);

		JwtBuilder constructorToken = Jwts.builder ();
		constructorToken.subject (email);
		constructorToken.issuedAt (fechaCreacion);
		constructorToken.expiration (fechaCaducidad);
		constructorToken.signWith (clave);

		return constructorToken.compact ();

	}

	/**
	 * Comprueba la firma y la caducidad de un token y devuelve el email que contiene.
	 *
	 * @param token token JWT recibido en la cabecera Authorization
	 * @return email del usuario (campo sub del token)
	 * @throws io.jsonwebtoken.JwtException si el token está mal formado, tiene la firma alterada o ha caducado
	 */
	public String obtenerEmail (String token) {

		Claims contenido = parser.parseSignedClaims (token).getPayload ();

		return contenido.getSubject ();

	}

}
