package es.uvigo.esei.dai.hybridserver.webservice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;

import org.junit.jupiter.api.Test;

import es.uvigo.esei.dai.hybridserver.dao.InMemoryHtmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsltPageStore;

public class HybridServerServiceImplementationTest {
  private static final String HTML_UUID = "html-uuid";
  private static final String XML_UUID = "xml-uuid";
  private static final String XSD_UUID = "xsd-uuid";
  private static final String XSLT_UUID = "xslt-uuid";
  private static final String HTML = "<h1>HTML document</h1>";
  private static final String XML = "<document>XML</document>";
  private static final String XSD = "<schema/>";
  private static final String XSLT = "<stylesheet/>";

  @Test
  void providesUuidsAndContentForEachDocumentType() throws Exception {
    final HybridServerService service = createService();

    assertArrayEquals(new String[] {HTML_UUID}, service.getHtmlUuids());
    assertArrayEquals(new String[] {XML_UUID}, service.getXmlUuids());
    assertArrayEquals(new String[] {XSD_UUID}, service.getXsdUuids());
    assertArrayEquals(new String[] {XSLT_UUID}, service.getXsltUuids());

    assertEquals(HTML, service.getHtmlContent(HTML_UUID));
    assertEquals(XML, service.getXmlContent(XML_UUID));
    assertEquals(XSD, service.getXsdContent(XSD_UUID));
    assertEquals(XSLT, service.getXsltContent(XSLT_UUID));
  }

  @Test
  void providesTheXsdAssociatedWithAnXslt() throws Exception {
    final HybridServerService service = createService();

    assertEquals(XSD_UUID, service.getXsdUuidForXslt(XSLT_UUID));
  }

  @Test
  void returnsNullWhenRequestedUuidDoesNotExist() throws Exception {
    final HybridServerService service = createService();

    assertNull(service.getHtmlContent("missing"));
    assertNull(service.getXmlContent("missing"));
    assertNull(service.getXsdContent("missing"));
    assertNull(service.getXsltContent("missing"));
    assertNull(service.getXsdUuidForXslt("missing"));
  }

  private static HybridServerService createService() {
    final InMemoryXsltPageStore xsltPages = new InMemoryXsltPageStore(Map.of());
    xsltPages.insert(XSLT_UUID, XSLT, XSD_UUID);

    return new HybridServerServiceImplementation(
      new InMemoryHtmlPageStore(Map.of(HTML_UUID, HTML)),
      new InMemoryXmlPageStore(Map.of(XML_UUID, XML)),
      new InMemoryXsdPageStore(Map.of(XSD_UUID, XSD)),
      xsltPages
    );
  }
}
