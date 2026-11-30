package es.uvigo.esei.dai.hybridserver;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public class XMLConfigurationLoader {
  private static final String XSD_RESOURCE = "/configuration.xsd";

  public Configuration load(Reader reader) throws Exception {
    final Document document;

    try {
      document = parseAndValidate(reader);
    } catch (Exception e) {
      throw new Exception("Invalid XML configuration: " + e.getMessage(), e);
    }

    final Element root = document.getDocumentElement();
    validateElementName(root, "configuration");

    final int httpPort = Integer.parseInt(
      requireText(root, "http")
    );
    final int numClients = Integer.parseInt(
      requireText(root, "numClients")
    );
    final String webServiceURL = textOrNull(root, "webservice");
    final Element database = requireElement(root, "database");
    final String dbUser = requireText(database, "user");
    final String dbPassword = requireText(database, "password");
    final String dbURL = requireText(database, "url");

    final List<ServerConfiguration> servers = new ArrayList<>();
    final Element serversElement = requireElement(root, "servers");
    final NodeList serverElements = serversElement.getElementsByTagNameNS("*", "server");

    for (int i = 0; i < serverElements.getLength(); i++) {
      final Element server = (Element) serverElements.item(i);
      final String name = requireAttribute(server, "name");
      final String wsdl = requireAttribute(server, "wsdl");
      final String namespace = requireAttribute(server, "namespace");
      final String service = requireAttribute(server, "service");
      final String httpAddress = requireAttribute(server, "httpAddress");
      servers.add(new ServerConfiguration(name, wsdl, namespace, service, httpAddress));
    }

    return new Configuration(
      httpPort,
      numClients,
      webServiceURL,
      dbUser,
      dbPassword,
      dbURL,
      servers
    );
  }

  private Document parseAndValidate(Reader reader) throws Exception {
    final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);
    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
    factory.setXIncludeAware(false);
    factory.setExpandEntityReferences(false);

    try (InputStream schemaInput = XMLConfigurationLoader.class.getResourceAsStream(XSD_RESOURCE)) {
      if (schemaInput == null)
        throw new IOException("Missing configuration schema resource " + XSD_RESOURCE);

      final SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
      schemaFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
      schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
      final Schema schema = schemaFactory.newSchema(new StreamSource(schemaInput, XSD_RESOURCE));
      factory.setSchema(schema);

      final DocumentBuilder builder = factory.newDocumentBuilder();
      builder.setErrorHandler(new DefaultHandler() {
        @Override
        public void error(SAXParseException exception) throws SAXException {
          throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
          throw exception;
        }
      });

      return builder.parse(new org.xml.sax.InputSource(reader));
    }
  }

  private static void validateElementName(Element element, String name) throws Exception {
    if (!name.equals(element.getLocalName()))
      throw new Exception("Expected root element '" + name + "'");
  }

  private static Element requireElement(Element parent, String localName) throws Exception {
    final NodeList elements = parent.getElementsByTagNameNS("*", localName);

    if (elements.getLength() == 0)
      throw new Exception("Missing required element '" + localName + "'");

    return (Element) elements.item(0);
  }

  private static String requireText(Element parent, String localName) throws Exception {
    final String value = textOrNull(parent, localName);

    if (value == null || value.trim().isEmpty())
      throw new Exception("Missing required element '" + localName + "'");

    return value.trim();
  }

  private static String textOrNull(Element parent, String localName) {
    final NodeList elements = parent.getElementsByTagNameNS("*", localName);

    if (elements.getLength() == 0)
      return null;

    final String value = elements.item(0).getTextContent();
    return value == null || value.trim().isEmpty() ? null : value.trim();
  }

  private static String requireAttribute(Element element, String name) throws Exception {
    final String value = element.getAttribute(name);

    if (value == null || value.trim().isEmpty())
      throw new Exception("Missing required attribute '" + name + "'");

    return value.trim();
  }
}
