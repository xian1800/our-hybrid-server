package es.uvigo.esei.dai.hybridserver.xml;

import java.io.IOException;
import java.io.StringReader;
import java.sql.SQLException;
import java.util.Optional;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.xml.sax.SAXException;

import es.uvigo.esei.dai.hybridserver.dao.XsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsltPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XmlPageStore;
import es.uvigo.esei.dai.hybridserver.http.DocumentController;
import es.uvigo.esei.dai.hybridserver.http.HTTPHeaders;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequest;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequestMethod;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponse;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponseStatus;
import es.uvigo.esei.dai.hybridserver.http.MIME;
import es.uvigo.esei.dai.hybridserver.webservice.DocumentType;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServers;

public final class XMLController extends DocumentController {
  private final XsltPageStore xsltPages;
  private final XsdPageStore xsdPages;

  public XMLController(XmlPageStore xmlPages, XsltPageStore xsltPages, XsdPageStore xsdPages) {
    this(xmlPages, xsltPages, xsdPages, RemoteServers.none());
  }

  public XMLController(
    XmlPageStore xmlPages, XsltPageStore xsltPages, XsdPageStore xsdPages, RemoteServers remoteServers
  ) {
    super(xmlPages, DocumentType.XML, MIME.APPLICATION_XML.getMime(), remoteServers);
    this.xsltPages = xsltPages;
    this.xsdPages = xsdPages;
  }

  @Override
  public HTTPResponse handle(HTTPRequest request) throws SQLException {
    if (request.getMethod() != HTTPRequestMethod.GET)
      return super.handle(request);

    final String xmlUuid = request.getResourceParameters().get("uuid");
    final String xsltUuid = request.getResourceParameters().get("xslt");

    if (xmlUuid == null || xsltUuid == null)
      return super.handle(request);

    // Cada documento se busca primero en local y, si no está, en el resto de servidores.
    final Optional<String> xml = this.findContent(xmlUuid);
    if (xml.isEmpty())
      return responseWithStatus(HTTPResponseStatus.S404);

    final Optional<String> xsdUuid = this.findXsdUuid(xsltUuid);
    if (xsdUuid.isEmpty())
      return responseWithStatus(HTTPResponseStatus.S404);

    final Optional<String> xsd = this.findXsd(xsdUuid.get());
    if (xsd.isEmpty())
      return responseWithStatus(HTTPResponseStatus.S404);

    if (!isValid(xml.get(), xsd.get()))
      return responseWithStatus(HTTPResponseStatus.S400);

    final HTTPResponse response = new HTTPResponse();
    response.setContent(xml.get());
    response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.APPLICATION_XML.getMime());
    return response;
  }

  private Optional<String> findXsdUuid(String xsltUuid) throws SQLException {
    final Optional<String> local = this.xsltPages.findXsdUuid(xsltUuid);

    return local.isPresent() ? local : this.remoteServers.findXsdUuidForXslt(xsltUuid);
  }

  private Optional<String> findXsd(String xsdUuid) throws SQLException {
    final Optional<String> local = this.xsdPages.findContent(xsdUuid);

    return local.isPresent() ? local : this.remoteServers.findContent(DocumentType.XSD, xsdUuid);
  }

  private static HTTPResponse responseWithStatus(HTTPResponseStatus status) {
    final HTTPResponse response = new HTTPResponse();
    response.setStatus(status);
    return response;
  }

  private static boolean isValid(String xml, String xsd) throws SQLException {
    final Schema schema;

    try {
      final SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
      factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
      schema = factory.newSchema(new StreamSource(new StringReader(xsd)));
    } catch (SAXException e) {
      throw new SQLException("The XSD associated with the XSLT is invalid", e);
    }

    try {
      schema.newValidator().validate(new StreamSource(new StringReader(xml)));
      return true;
    } catch (SAXException e) {
      return false;
    } catch (IOException e) {
      throw new SQLException("Could not read the XML document during validation", e);
    }
  }

}
