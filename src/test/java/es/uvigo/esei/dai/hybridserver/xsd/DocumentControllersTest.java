package es.uvigo.esei.dai.hybridserver.xsd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.Map;

import org.junit.jupiter.api.Test;

import es.uvigo.esei.dai.hybridserver.dao.InMemoryXmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsltPageStore;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequest;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponse;
import es.uvigo.esei.dai.hybridserver.xml.XMLController;

class DocumentControllersTest {
  private static final String UUID = "12345678-1234-1234-1234-123456789012";

  @Test
  void xsdAndXmlDocumentsUseApplicationXmlContentType() throws Exception {
    final XSDController xsdController = new XSDController(
      new InMemoryXsdPageStore(Map.of(UUID, "<xs:schema/>"))
    );
    final XMLController xmlController = new XMLController(
      new InMemoryXmlPageStore(Map.of(UUID, "<document/>")),
      new InMemoryXsltPageStore(Map.of()),
      new InMemoryXsdPageStore(Map.of())
    );

    final HTTPResponse xsdResponse = xsdController.handle(getRequest("/xsd?uuid=" + UUID));
    final HTTPResponse xmlResponse = xmlController.handle(getRequest("/xml?uuid=" + UUID));

    assertEquals("application/xml", xsdResponse.getParameters().get("Content-Type"));
    assertEquals("application/xml", xmlResponse.getParameters().get("Content-Type"));
  }

  @Test
  void documentListsUseHtmlContentType() throws Exception {
    final XSDController controller = new XSDController(
      new InMemoryXsdPageStore(Map.of(UUID, "<xs:schema/>"))
    );

    final HTTPResponse response = controller.handle(getRequest("/xsd"));

    assertEquals("text/html", response.getParameters().get("Content-Type"));
  }

  @Test
  void documentListsRenderEachUuidAsASeparateListItem() throws Exception {
    final String secondUuid = "87654321-4321-4321-4321-210987654321";
    final XSDController controller = new XSDController(
      new InMemoryXsdPageStore(Map.of(UUID, "<xs:schema/>", secondUuid, "<xs:schema/>"))
    );

    final String content = controller.handle(getRequest("/xsd")).getContent();

    assertTrue(content.startsWith("<!DOCTYPE html>"));
    assertTrue(content.contains("<ul>"));
    assertTrue(content.contains("<li><a href=\"xsd?uuid=" + UUID + "\">" + UUID + "</a></li>"));
    assertTrue(content.contains("<li><a href=\"xsd?uuid=" + secondUuid + "\">" + secondUuid + "</a></li>"));
  }

  @Test
  void createdDocumentResponseIsACompleteHtmlPage() throws Exception {
    final String body = "xsd=%3Cxs%3Aschema%2F%3E";
    final HTTPRequest request = new HTTPRequest(
      new StringReader(
        "POST /xsd HTTP/1.1\r\n"
          + "Content-Type: application/x-www-form-urlencoded\r\n"
          + "Content-Length: " + body.length() + "\r\n\r\n" + body
      )
    );
    final XSDController controller = new XSDController(new InMemoryXsdPageStore(Map.of()));

    final String content = controller.handle(request).getContent();

    assertTrue(content.startsWith("<!DOCTYPE html>"));
    assertTrue(content.contains("<html lang=\"en\">"));
    assertTrue(content.contains("<a href=\"xsd?uuid="));
    assertTrue(content.endsWith("</html>"));
  }

  private static HTTPRequest getRequest(String path) throws Exception {
    return new HTTPRequest(new StringReader("GET " + path + " HTTP/1.1\r\n\r\n"));
  }
}
