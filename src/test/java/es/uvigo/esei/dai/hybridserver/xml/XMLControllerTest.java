package es.uvigo.esei.dai.hybridserver.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringReader;
import java.util.Map;

import org.junit.jupiter.api.Test;

import es.uvigo.esei.dai.hybridserver.dao.InMemoryXmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsltPageStore;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequest;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponse;

public class XMLControllerTest {
  private static final String XML_UUID = "12345678-1234-1234-1234-123456789012";
  private static final String XSLT_UUID = "87654321-4321-4321-4321-210987654321";
  private static final String XSD_UUID = "11223344-5566-7788-9900-aabbccddeeff";
  private static final String XML = "<message>Hello</message>";
  private static final String XSD =
    "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
      + "<xs:element name=\"message\" type=\"xs:string\"/>"
      + "</xs:schema>";

  @Test
  void validXmlIsReturnedUntransformedWhenXsltIsRequested() throws Exception {
    final HTTPResponse response = controller(XML, true).handle(request());

    assertEquals(200, response.getStatus().getCode());
    assertEquals(XML, response.getContent());
    assertEquals("application/xml", response.getParameters().get("Content-Type"));
  }

  @Test
  void xmlThatDoesNotMatchTheAssociatedXsdReturnsBadRequest() throws Exception {
    final HTTPResponse response = controller("<other/>", true).handle(request());

    assertEquals(400, response.getStatus().getCode());
  }

  @Test
  void unknownXsltReturnsNotFound() throws Exception {
    final HTTPResponse response = controller(XML, false).handle(request());

    assertEquals(404, response.getStatus().getCode());
  }

  private static XMLController controller(String xml, boolean includeXslt) throws Exception {
    final InMemoryXsltPageStore xslts = new InMemoryXsltPageStore(Map.of());
    if (includeXslt)
      xslts.insert(XSLT_UUID, "<xsl:stylesheet/>", XSD_UUID);

    return new XMLController(
      new InMemoryXmlPageStore(Map.of(XML_UUID, xml)),
      xslts,
      new InMemoryXsdPageStore(Map.of(XSD_UUID, XSD))
    );
  }

  private static HTTPRequest request() throws Exception {
    return new HTTPRequest(
      new StringReader("GET /xml?uuid=" + XML_UUID + "&xslt=" + XSLT_UUID + " HTTP/1.1\r\n\r\n")
    );
  }
}
