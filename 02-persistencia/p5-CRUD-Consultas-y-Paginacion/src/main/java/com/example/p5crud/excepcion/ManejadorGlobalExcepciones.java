package com.example.p5crud.excepcion;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Manejador global de excepciones para todos los controladores MVC de la aplicación.
 *
 * @ControllerAdvice intercepta excepciones lanzadas desde cualquier @Controller (o desde
 * los servicios que estos invocan) para no repetir bloques try/catch en cada método
 * ni mostrar al usuario la pantalla de error genérica de Spring (Whitelabel Error Page).
 */
@ControllerAdvice
public class ManejadorGlobalExcepciones {

	/**
	 * Captura errores de recurso inexistente (por ejemplo, GET /animales/999/editar)
	 * y devuelve una página HTML limpia con código de estado HTTP 404 (Not Found).
	 */
	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ModelAndView manejarNoEncontrado(RecursoNoEncontradoException ex) {
		ModelAndView mav = new ModelAndView("error/404");
		mav.setStatus(HttpStatus.NOT_FOUND);
		mav.addObject("mensaje", ex.getMessage());
		return mav;
	}

	/**
	 * Captura violaciones de integridad referencial o unicidad lanzadas por la base de datos
	 * (traducidas por Spring desde SQLException a DataIntegrityViolationException).
	 *
	 * Caso didáctico principal: intentar eliminar una Especie que todavía tiene animales
	 * apuntando a ella mediante la clave foránea animal.especie_id.
	 * Se responde con HTTP 409 (Conflict) y una explicación clara para la persona usuaria.
	 */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ModelAndView manejarIntegridadReferencial(DataIntegrityViolationException ex) {
		ModelAndView mav = new ModelAndView("error/integridad");
		mav.setStatus(HttpStatus.CONFLICT);
		mav.addObject("mensaje",
				"No se puede completar la operación porque existen registros relacionados "
						+ "en la base de datos o el valor ya está registrado.");
		mav.addObject("detalleTecnico", ex.getMostSpecificCause().getMessage());
		return mav;
	}
}
