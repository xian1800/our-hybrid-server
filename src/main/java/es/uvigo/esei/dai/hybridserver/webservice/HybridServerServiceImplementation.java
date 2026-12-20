package es.uvigo.esei.dai.hybridserver.webservice;

import java.sql.SQLException;
import java.util.Objects;

import es.uvigo.esei.dai.hybridserver.dao.HtmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsltPageStore;
import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceException;

@WebService(
  endpointInterface = "es.uvigo.esei.dai.hybridserver.webservice.HybridServerService",
  serviceName = "HybridServerService",
  targetNamespace = "http://hybridserver.dai.esei.uvigo.es/"
)
public class HybridServerServiceImplementation implements HybridServerService {
  private final HtmlPageStore htmlPages;
  private final XmlPageStore xmlPages;
  private final XsdPageStore xsdPages;
  private final XsltPageStore xsltPages;

  public HybridServerServiceImplementation(
    HtmlPageStore htmlPages,
    XmlPageStore xmlPages,
    XsdPageStore xsdPages,
    XsltPageStore xsltPages
  ) {
    this.htmlPages = Objects.requireNonNull(htmlPages, "htmlPages");
    this.xmlPages = Objects.requireNonNull(xmlPages, "xmlPages");
    this.xsdPages = Objects.requireNonNull(xsdPages, "xsdPages");
    this.xsltPages = Objects.requireNonNull(xsltPages, "xsltPages");
  }

  @Override
  public String[] getHtmlUuids() {
    return query(() -> this.htmlPages.listUuids().toArray(String[]::new));
  }

  @Override
  public String[] getXmlUuids() {
    return query(() -> this.xmlPages.listUuids().toArray(String[]::new));
  }

  @Override
  public String[] getXsdUuids() {
    return query(() -> this.xsdPages.listUuids().toArray(String[]::new));
  }

  @Override
  public String[] getXsltUuids() {
    return query(() -> this.xsltPages.listUuids().toArray(String[]::new));
  }

  @Override
  public String getHtmlContent(String uuid) {
    return query(() -> this.htmlPages.findContent(uuid).orElse(null));
  }

  @Override
  public String getXmlContent(String uuid) {
    return query(() -> this.xmlPages.findContent(uuid).orElse(null));
  }

  @Override
  public String getXsdContent(String uuid) {
    return query(() -> this.xsdPages.findContent(uuid).orElse(null));
  }

  @Override
  public String getXsltContent(String uuid) {
    return query(() -> this.xsltPages.findContent(uuid).orElse(null));
  }

  @Override
  public String getXsdUuidForXslt(String xsltUuid) {
    return query(() -> this.xsltPages.findXsdUuid(xsltUuid).orElse(null));
  }

  private static <T> T query(DatabaseQuery<T> query) {
    try {
      return query.run();
    } catch (SQLException e) {
      throw new WebServiceException("Database error: " + e.getMessage(), e);
    }
  }

  @FunctionalInterface
  private interface DatabaseQuery<T> {
    T run() throws SQLException;
  }
}
