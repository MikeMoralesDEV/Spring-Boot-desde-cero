package com.example.p3cookies.controlador;

import java.time.Duration;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PreferenciaControlador {
	@GetMapping("/")
	public String inicio(@CookieValue(name = "vista", defaultValue = "amplia") String vista, Model modelo) {
		// @CookieValue lee la cookie que el navegador envía en esta petición.
		// El usuario puede modificarla: solo aceptamos los dos valores conocidos.
		// Si falta o se ha manipulado, presentamos la vista amplia por defecto.
		modelo.addAttribute("vista", "compacta".equals(vista) ? "compacta" : "amplia");
		return "inicio";
	}

	@PostMapping("/preferencia")
	public String guardar(@RequestParam String vista, HttpServletRequest peticion, HttpServletResponse respuesta) {
		// No confiamos en que el navegador haya enviado una de las opciones del formulario.
		if (!"amplia".equals(vista) && !"compacta".equals(vista)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preferencia no válida");
		}

		// Set-Cookie pide al navegador que guarde el valor; no lo guarda en HttpSession.
		// Path incluye la aplicación, Max-Age dura siete días, HttpOnly impide leer
		// la cookie desde JavaScript y SameSite=Lax limita su envío entre sitios.
		// Secure se activa con HTTPS; en HTTP local se omite para poder probar.
		String contexto = peticion.getContextPath();
		ResponseCookie cookie = ResponseCookie.from("vista", vista)
				.path(contexto.isEmpty() ? "/" : contexto + "/")
				.maxAge(Duration.ofDays(7))
				.httpOnly(true)
				.secure(peticion.isSecure())
				.sameSite("Lax")
				.build();
		respuesta.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		// POST/Redirect/GET: la nueva petición GET recibirá la cookie del navegador.
		return "redirect:/";
	}
}
