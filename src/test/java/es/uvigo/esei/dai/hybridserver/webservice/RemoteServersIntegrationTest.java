package es.uvigo.esei.dai.hybridserver.webservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.net.ServerSocket;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryHtmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.InMemoryXsltPageStore;
import es.uvigo.esei.dai.hybridserver.html.HTMLController;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequest;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponse;
import es.uvigo.esei.dai.hybridserver.xslt.XSLTController;
import jakarta.xml.ws.Endpoint;

public class RemoteServersIntegrationTest {
  private static final String NAMESPACE = "http://hybridserver.dai.esei.uvigo.es/";
  private static final String HTML_UUID = "remote-html-uuid";
  private static final String HTML_CONTENT = "<h1>Remote page</h1>";
  private static final String XSD_UUID = "remote-xsd-uuid";
  private static final String XSD_CONTENT = "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"/>";

  private Endpoint endpoint;
  private RemoteServers remoteServers;

  @BeforeEach
  void publishRemoteServer() throws Exception {
    final int port;
    try (ServerSocket socket = new ServerSocket(0)) {
      port = socket.getLocalPort();
    }

    final String serviceAddress = "http://localhost:" + port + "/hybridserver";
    final HybridServerServiceImplementation implementation = new HybridServerServiceImplementation(
      new InMemoryHtmlPageStore(Map.of(HTML_UUID, HTML_CONTENT)),
      new InMemoryXmlPageStore(Map.of()),
      new InMemoryXsdPageStore(Map.of(XSD_UUID, XSD_CONTENT)),
      new InMemoryXsltPageStore(Map.of())
    );
    this.endpoint = Endpoint.publish(serviceAddress, implementation);
    this.remoteServers = new RemoteServers(List.of(
      new ServerConfiguration(
        "Remote test server",
        serviceAddress + "?wsdl",
        NAMESPACE,
        "HybridServerService",
        "http://localhost:10002/"
      )
    ));
  }

  @AfterEach
  void stopRemoteServer() {
    if (this.endpoint != null)
      this.endpoint.stop();
  }

  @Test
  void retrievesMissingHtmlFromRemoteServer() throws Exception {
    final HTMLController controller = new HTMLController(
      new InMemoryHtmlPageStore(Map.of()),
      this.remoteServers
    );

    final HTTPResponse response = controller.handle(getRequest("/html?uuid=" + HTML_UUID));

    assertEquals(200, response.getStatus().getCode());
    assertEquals(HTML_CONTENT, response.getContent());
    assertEquals("text/html", response.getParameters().get("Content-Type"));
  }

  @Test
  void remoteListingLinksToTheHttpAddressOfTheOwningServer() throws Exception {
    final HTMLController controller = new HTMLController(
      new InMemoryHtmlPageStore(Map.of()),
      this.remoteServers
    );

    final HTTPResponse response = controller.handle(getRequest("/html"));

    assertTrue(response.getContent().contains(
      "<li><a href=\"http://localhost:10002/html?uuid=" + HTML_UUID + "\">" + HTML_UUID + "</a></li>"
    ));
  }

  @Test
  void acceptsAnXsltWhoseXsdIsStoredOnARemoteServer() throws Exception {
    final InMemoryXsltPageStore localXsltPages = new InMemoryXsltPageStore(Map.of());
    final XSLTController controller = new XSLTController(
      localXsltPages,
      new InMemoryXsdPageStore(Map.of()),
      this.remoteServers
    );
    final String body = "xslt=%3Cxsl%3Astylesheet%2F%3E&xsd=" + XSD_UUID;
    final String request =
      "POST /xslt HTTP/1.1\r\n"
        + "Content-Type: application/x-www-form-urlencoded\r\n"
        + "Content-Length: " + body.length() + "\r\n\r\n"
        + body;

    final HTTPResponse response = controller.handle(new HTTPRequest(new StringReader(request)));

    assertEquals(200, response.getStatus().getCode());
    final String createdXsltUuid = localXsltPages.listUuids().get(0);
    assertEquals(XSD_UUID, localXsltPages.findXsdUuid(createdXsltUuid).orElseThrow());
  }

  private static HTTPRequest getRequest(String path) throws Exception {
    return new HTTPRequest(new StringReader("GET " + path + " HTTP/1.1\r\n\r\n"));
  }
}
