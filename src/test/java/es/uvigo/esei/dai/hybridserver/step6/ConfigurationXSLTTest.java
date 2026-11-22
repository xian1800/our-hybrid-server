package es.uvigo.esei.dai.hybridserver.step6;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.InputStream;
import java.io.StringWriter;

import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.junit.jupiter.api.Test;

public class ConfigurationXSLTTest {
  @Test
  public void testConfigurationIsPresentedAsHtml() throws Exception {
    final InputStream xml = getClass().getResourceAsStream("/configuration.xml");
    final InputStream xsl = getClass().getResourceAsStream("/configuration.xsl");
    final StringWriter output = new StringWriter();

    TransformerFactory.newInstance().newTransformer(new StreamSource(xsl))
      .transform(new StreamSource(xml), new StreamResult(output));

    final String html = output.toString();
    assertThat(html, containsString("Hybrid Server configuration"));
    assertThat(html, containsString("jdbc:mysql://localhost:3306/hsdb"));
    assertThat(html, containsString("Server 2"));
  }
}
