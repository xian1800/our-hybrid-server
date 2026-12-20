package es.uvigo.esei.dai.hybridserver.webservice;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Tipos de documento del sistema y el método del servicio Web que corresponde a cada uno.
 */
public enum DocumentType {
  HTML("html", HybridServerService::getHtmlUuids, HybridServerService::getHtmlContent),
  XML("xml", HybridServerService::getXmlUuids, HybridServerService::getXmlContent),
  XSD("xsd", HybridServerService::getXsdUuids, HybridServerService::getXsdContent),
  XSLT("xslt", HybridServerService::getXsltUuids, HybridServerService::getXsltContent);

  private final String resourceName;
  private final Function<HybridServerService, String[]> listUuids;
  private final BiFunction<HybridServerService, String, String> findContent;

  DocumentType(
    String resourceName,
    Function<HybridServerService, String[]> listUuids,
    BiFunction<HybridServerService, String, String> findContent
  ) {
    this.resourceName = resourceName;
    this.listUuids = listUuids;
    this.findContent = findContent;
  }

  public String getResourceName() {
    return this.resourceName;
  }

  String[] listUuids(HybridServerService service) {
    return this.listUuids.apply(service);
  }

  String findContent(HybridServerService service, String uuid) {
    return this.findContent.apply(service, uuid);
  }
}
