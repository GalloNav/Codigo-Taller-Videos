package com.constancias;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/**
 * Verifica que la pantalla estática incluya el historial de constancias y que exista
 * la configuración local con H2 en memoria.
 */
class PantallaHistorialTest {

	private static String recurso(String ruta) throws IOException {
		try (InputStream in = PantallaHistorialTest.class.getResourceAsStream(ruta)) {
			assertThat(in).as("recurso %s", ruta).isNotNull();
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	@Test
	void pantallaTieneTablaDeHistorialConSusColumnas() throws IOException {
		String html = recurso("/static/index.html");
		assertThat(html).contains("id=\"historial\"");
		assertThat(html).contains("<th>Folio</th>", "<th>Periodo</th>", "<th>Estado</th>", "<th>Fecha de emisión</th>");
	}

	@Test
	void pantallaConsultaElHistorialYLoRefrescaTrasGenerar() throws IOException {
		String html = recurso("/static/index.html");
		assertThat(html).contains("function cargarHistorial(");
		assertThat(html).contains("c.folio", "c.periodoClave", "c.estado", "c.emitidaEn");
		int generar = html.indexOf("$('generar').onclick");
		assertThat(generar).isPositive();
		assertThat(html.indexOf("cargarHistorial(", generar)).as("refresca tras generar").isPositive();
	}

	@Test
	void pantallaMuestraElMensajeDeErrorDelConflicto() throws IOException {
		String html = recurso("/static/index.html");
		assertThat(html).contains("status===409");
		assertThat(html).contains("id=\"error\"");
	}

	@Test
	void perfilLocalUsaH2EnMemoriaConConsola() throws IOException {
		Properties p = new Properties();
		p.load(new java.io.StringReader(recurso("/application-local.properties")));
		assertThat(p.getProperty("spring.datasource.url")).startsWith("jdbc:h2:mem:constancias");
		assertThat(p.getProperty("spring.datasource.username")).isEqualTo("sa");
		assertThat(p.getProperty("spring.datasource.password")).isEmpty();
		assertThat(p.getProperty("spring.h2.console.enabled")).isEqualTo("true");
	}
}
