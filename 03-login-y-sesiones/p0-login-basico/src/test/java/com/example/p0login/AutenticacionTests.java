package com.example.p0login;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AutenticacionTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void paginaPrivadaRedirigeAlLoginSiNoHaySesion() throws Exception {
		mockMvc.perform(get("/privado"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void formulariosIncluyenElTokenCsrf() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"_csrf\"")));
	}

	@Test
	void estilosPublicosSePuedenCargarSinIniciarSesion() throws Exception {
		mockMvc.perform(get("/css/estilos.css"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("--violeta: #6959d9")));
	}

	@Test
	void credencialesValidasPermitenEntrarYCerrarSesion() throws Exception {
		MvcResult resultadoLogin = mockMvc.perform(post("/login")
						.param("username", "alumno")
						.param("password", "p0-clave-demo")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andReturn();

		MockHttpSession sesion = (MockHttpSession) resultadoLogin.getRequest().getSession(false);

		mockMvc.perform(get("/privado").session(sesion))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"_csrf\"")));

		mockMvc.perform(post("/logout").session(sesion).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?logout"));

		mockMvc.perform(get("/privado").session(sesion))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void credencialesIncorrectasNoPermitenEntrar() throws Exception {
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
}
