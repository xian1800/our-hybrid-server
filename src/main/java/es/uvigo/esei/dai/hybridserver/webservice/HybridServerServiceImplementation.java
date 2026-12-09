package es.uvigo.esei.dai.hybridserver.webservice;

import java.sql.SQLException;
import java.util.Objects;

import es.uvigo.esei.dai.hybridserver.dao.HtmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsltPageStore;

public final class HybridServerServiceImplementation implements HybridServerService {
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
  public String[] getHtmlUuids() throws SQLException {
    return this.htmlPages.listUuids().toArray(String[]::new);
  }

  @Override
  public String[] getXmlUuids() throws SQLException {
    return this.xmlPages.listUuids().toArray(String[]::new);
  }

  @Override
  public String[] getXsdUuids() throws SQLException {
    return this.xsdPages.listUuids().toArray(String[]::new);
  }

  @Override
  public String[] getXsltUuids() throws SQLException {
    return this.xsltPages.listUuids().toArray(String[]::new);
  }

  @Override
  public String getHtmlContent(String uuid) throws SQLException {
    return this.htmlPages.findContent(uuid).orElse(null);
  }

  @Override
  public String getXmlContent(String uuid) throws SQLException {
    return this.xmlPages.findContent(uuid).orElse(null);
  }

  @Override
  public String getXsdContent(String uuid) throws SQLException {
    return this.xsdPages.findContent(uuid).orElse(null);
  }

  @Override
  public String getXsltContent(String uuid) throws SQLException {
    return this.xsltPages.findContent(uuid).orElse(null);
  }

  @Override
  public String getXsdUuidForXslt(String xsltUuid) throws SQLException {
    return this.xsltPages.findXsdUuid(xsltUuid).orElse(null);
  }
}
