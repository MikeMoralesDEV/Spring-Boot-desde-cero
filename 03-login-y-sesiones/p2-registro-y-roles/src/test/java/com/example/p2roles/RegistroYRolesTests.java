package com.example.p2roles;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.p2roles.modelo.Rol;
import com.example.p2roles.modelo.Usuario;
import com.example.p2roles.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "p2.usuario-demo.contrasena=p2-clave-demo")
@AutoConfigureMockMvc
@Transactional
class RegistroYRolesTests {
	@Autowired MockMvc mvc;
	@Autowired UsuarioRepositorio repositorio;
	@Autowired PasswordEncoder encoder;

	private MockHttpSession login(String usuario, String password) throws Exception {
		var resultado = mvc.perform(post("/login").param("username", usuario).param("password", password).with(csrf()))
				.andExpect(status().is3xxRedirection()).andReturn();
		MockHttpSession sesion = (MockHttpSession) resultado.getRequest().getSession(false);
		assertNotNull(sesion);
		return sesion;
	}

	@Test
	void accesoPorRolYBotonEnElMenu() throws Exception {
		mvc.perform(get("/encargado")).andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
		var trabajador = login("trabajador", "p2-clave-demo");
		mvc.perform(get("/privado").session(trabajador)).andExpect(status().isOk())
				.andExpect(content().string(not(containsString("Zona del encargado"))));
		mvc.perform(get("/encargado").session(trabajador)).andExpect(status().isForbidden());
		mvc.perform(get("/encargado/subruta").session(trabajador)).andExpect(status().isForbidden());

		var encargado = login("encargado", "p2-clave-demo");
		mvc.perform(get("/privado").session(encargado)).andExpect(status().isOk())
				.andExpect(content().string(containsString("Zona del encargado")));
		mvc.perform(get("/encargado").session(encargado)).andExpect(status().isOk())
				.andExpect(content().string(containsString("Solo el rol ENCARGADO")));
	}

	@Test
	void registroSiempreAsignaTrabajadorYPermiteLogin() throws Exception {
		String nombre = "test." + java.util.UUID.randomUUID().toString().replace("-", "");
		mvc.perform(post("/registro").with(csrf()).param("nombreUsuario", nombre)
				.param("nombreVisible", "Persona nueva").param("contrasena", "clave-de-prueba")
				.param("rol", "ENCARGADO"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?registro"));
		Usuario usuario = repositorio.findByNombreUsuario(nombre).orElseThrow();
		assertEquals(Rol.TRABAJADOR, usuario.getRol());
		assertTrue(encoder.matches("clave-de-prueba", usuario.getContrasenaHash()));
		assertNotEquals("clave-de-prueba", usuario.getContrasenaHash());
		var sesion = login(nombre, "clave-de-prueba");
		mvc.perform(get("/privado").session(sesion)).andExpect(status().isOk())
				.andExpect(content().string(containsString("Persona nueva")));
		mvc.perform(get("/encargado").session(sesion)).andExpect(status().isForbidden());
	}

	@Test
	void validacionDuplicadosYProteccionCsrf() throws Exception {
		mvc.perform(get("/registro")).andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"_csrf\"")));
		mvc.perform(post("/registro").param("nombreUsuario", "otro")).andExpect(status().isForbidden());
		mvc.perform(post("/registro").with(csrf()).param("nombreUsuario", "trabajador")
				.param("nombreVisible", "Ana").param("contrasena", "clave-de-prueba"))
				.andExpect(status().isOk()).andExpect(content().string(containsString("ya existe")));
		mvc.perform(post("/registro").with(csrf()).param("nombreUsuario", "!")
				.param("nombreVisible", "").param("contrasena", "corta"))
				.andExpect(status().isOk()).andExpect(content().string(containsString("Escribe tu nombre visible")));
		mvc.perform(post("/registro").with(csrf()).param("nombreUsuario", "prueba-byte")
				.param("nombreVisible", "Nombre").param("contrasena", "á".repeat(37)))
				.andExpect(status().isOk()).andExpect(content().string(containsString("72 bytes")));
		mvc.perform(post("/login").with(csrf()).param("username", "trabajador").param("password", "incorrecta"))
				.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void cierreDeSesionInvalidaAcceso() throws Exception {
		var sesion = login("encargado", "p2-clave-demo");
		mvc.perform(post("/logout").session(sesion)).andExpect(status().isForbidden());
		mvc.perform(post("/logout").session(sesion).with(csrf())).andExpect(redirectedUrl("/login?logout"));
		mvc.perform(get("/encargado").session(sesion)).andExpect(status().is3xxRedirection());
	}
}
