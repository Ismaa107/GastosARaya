package com.isma.gastosaraya.dto;

import com.isma.gastosaraya.model.MetodoPago;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Bean Validation: las anotaciones de los atributos son reglas que se
// comprueban cuando el controlador recibe el DTO con @Valid.
// Si alguna no se cumple, la petición se rechaza con un 400 y el texto de "message".
/**
 * Datos que envía el cliente para crear o editar un gasto.
 * No incluye el usuario ni el campo eliminado: el usuario
 * lo pone el servidor y el borrado tiene su propio endpoint.
 */
@Getter
@Setter
@NoArgsConstructor
public class GastoRequest {

	// @NotBlank: para textos. No admite null, "" ni un texto solo con espacios.
	// @Size (max): longitud máxima. Coincide con el varchar (50) de la V1.
	@NotBlank (message = "Introduce el nombre del gasto.")
	@Size (max = 50, message = "El nombre no puede superar los 50 caracteres.")
	private String nombre;

	// @NotNull: para lo que no es texto (números, fechas, etc).
	// @Positive: mayor que 0, como el check (importe > 0) de la V1.
	// @Digits: como mucho 10 dígitos enteros y 2 decimales, el límite de numeric (12, 2).
	// Sin él, PostgreSQL redondearía 45.805 a 45.81 sin avisar.
	@NotNull (message = "Introduce el importe.")
	@Positive (message = "El importe debe ser mayor que 0.")
	@Digits (integer = 10, fraction = 2, message = "El importe puede tener como mucho " +
													"10 dígitos enteros y 2 decimales.")
	private BigDecimal importe;

	// @PastOrPresent: hoy o antes, según la fecha del servidor. En JSON llega como "2000-01-01".
	@NotNull (message = "Introduce la fecha.")
	@PastOrPresent (message = "La fecha no puede ser futura.")
	private LocalDate fecha;

	// Solo llega el id: el servicio buscará la categoría (y responderá 404 si no existe).
	@NotNull (message = "Elige una categoría.")
	private Long categoriaId;

	// Opcional: sin anotaciones admite null. En JSON llega como "TARJETA".
	private MetodoPago metodoPago;

	// Opcional: @Size deja pasar null y solo comprueba la longitud si hay texto.
	@Size (max = 255, message = "La descripción no puede superar los 255 caracteres.")
	private String descripcion;

}
