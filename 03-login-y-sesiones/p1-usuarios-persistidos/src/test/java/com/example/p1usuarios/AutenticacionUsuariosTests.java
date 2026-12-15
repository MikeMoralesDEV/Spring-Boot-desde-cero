package com.example.p1usuarios;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.p1usuarios.config.UsuarioDemoInicializador;
import com.example.p1usuarios.modelo.Usuario;
import com.example.p1usuarios.repositorio.UsuarioRepositorio;
import com.example.p1usuarios.seguridad.UsuarioPrincipal;

@SpringBootTest(properties = "p1.usuario-demo.contrasena=p1-clave-demo")
@AutoConfigureMockMvc
class AutenticacionUsuariosTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private UsuarioDemoInicializador usuarioDemoInicializador;

	@Test
	void estilosPublicosSePuedenCargarSinIniciarSesion() throws Exception {
		mockMvc.perform(get("/css/estilos.css"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("--acento: #148d7b")));
	}

	@Test
	void creaTodasLasCuentasDemoUnaSolaVezYGuardaLosHashes() throws Exception {
		Usuario usuario = usuarioRepositorio.findByNombreUsuario("alumno").orElseThrow();
		long cantidadAntes = usuarioRepositorio.count();
		usuarioDemoInicializador.run();

		assertNotNull(usuario.getId());
		assertNotEquals("p1-clave-demo", usuario.getContrasenaHash());
		assertTrue(passwordEncoder.matches("p1-clave-demo", usuario.getContrasenaHash()));
		assertCuentaDemo("alumno", "Ana López");
		assertCuentaDemo("alumno2", "Carlos Ruiz");
		assertCuentaDemo("docente", "Marta García");
		assertEquals(cantidadAntes, usuarioRepositorio.count());
	}

	@Test
	void loginUsaLaCuentaPersistidaYSaludaConElNombreVisible() throws Exception {
		MvcResult resultadoLogin = mockMvc.perform(post("/login")
						.param("username", "alumno")
						.param("password", "p1-clave-demo")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/privado"))
				.andReturn();

		MockHttpSession sesion = (MockHttpSession) resultadoLogin.getRequest().getSession(false);
		assertNotNull(sesion);

		SecurityContext contexto = (SecurityContext) sesion.getAttribute(
				HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
		assertNotNull(contexto);
		assertTrue(contexto.getAuthentication().getPrincipal() instanceof UsuarioPrincipal);
		UsuarioPrincipal principal = (UsuarioPrincipal) contexto.getAuthentication().getPrincipal();
		assertNull(principal.getPassword(), "El hash no debe permanecer en el principal de la sesión.");

		mockMvc.perform(get("/privado").session(sesion))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Hola, <span class=\"nombre-visible\">Ana López</span>")));
	}

	@Test
	void otrasCuentasPersistidasMuestranSuPropioNombreVisible() throws Exception {
		MvcResult resultadoLogin = mockMvc.perform(post("/login")
						.param("username", "alumno2")
						.param("password", "p1-clave-demo")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/privado"))
				.andReturn();

		MockHttpSession sesion = (MockHttpSession) resultadoLogin.getRequest().getSession(false);
		assertNotNull(sesion);

		mockMvc.perform(get("/privado").session(sesion))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Hola, <span class=\"nombre-visible\">Carlos Ruiz</span>")));
	}

	private void assertCuentaDemo(String nombreUsuario, String nombreVisible) {
		Usuario usuario = usuarioRepositorio.findByNombreUsuario(nombreUsuario).orElseThrow();

		assertEquals(nombreVisible, usuario.getNombreVisible());
		assertTrue(passwordEncoder.matches("p1-clave-demo", usuario.getContrasenaHash()));
	}

	@Test
	void credencialesIncorrectasNoAutenticanAlUsuario() throws Exception {
		mockMvc.perform(post("/login")
						.param("username", "alumno")
						.param("password", "incorrecta")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?error"));

		mockMvc.perform(get("/privado"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void logoutCierraLaSesionAutenticada() throws Exception {
		MvcResult resultadoLogin = mockMvc.perform(post("/login")
						.param("username", "alumno")
						.param("password", "p1-clave-demo")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/privado"))
				.andReturn();

		MockHttpSession sesion = (MockHttpSession) resultadoLogin.getRequest().getSession(false);

		mockMvc.perform(post("/logout").session(sesion).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?logout"));

		mockMvc.perform(get("/privado").session(sesion))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}
}
