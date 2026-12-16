package com.example.p3cookies;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PreferenciaTests {
	@Autowired MockMvc mvc;

	@Test
	void guardaYRecuperaPreferencia() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk()).andExpect(model().attribute("vista", "amplia"));
		var resultado = mvc.perform(post("/preferencia").with(csrf()).param("vista", "compacta"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"))
				.andExpect(header().string("Set-Cookie", containsString("vista=compacta")))
				.andExpect(header().string("Set-Cookie", containsString("Max-Age=604800")))
				.andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
				.andExpect(header().string("Set-Cookie", containsString("SameSite=Lax")))
				.andReturn();
		Cookie cookie = resultado.getResponse().getCookie("vista");
		mvc.perform(get("/").cookie(cookie)).andExpect(model().attribute("vista", "compacta"))
				.andExpect(content().string(containsString("compacta")));
		mvc.perform(post("/preferencia").with(csrf()).secure(true).param("vista", "amplia"))
				.andExpect(header().string("Set-Cookie", containsString("Secure")));
	}

	@Test
	void rechazaValoresInvalidosYExigeCsrf() throws Exception {
		mvc.perform(post("/preferencia").with(csrf()).param("vista", "otro")).andExpect(status().isBadRequest());
		mvc.perform(post("/preferencia").param("vista", "compacta")).andExpect(status().isForbidden());
		mvc.perform(get("/").cookie(new Cookie("vista", "alterada")))
				.andExpect(model().attribute("vista", "amplia"));
	}
}
