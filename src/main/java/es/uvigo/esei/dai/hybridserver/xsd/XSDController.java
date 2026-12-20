package es.uvigo.esei.dai.hybridserver.xsd;

import es.uvigo.esei.dai.hybridserver.dao.XsdPageStore;
import es.uvigo.esei.dai.hybridserver.http.DocumentController;
import es.uvigo.esei.dai.hybridserver.http.MIME;
import es.uvigo.esei.dai.hybridserver.webservice.DocumentType;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServers;

public final class XSDController extends DocumentController {
  public XSDController(XsdPageStore pages) {
    this(pages, RemoteServers.none());
  }

  public XSDController(XsdPageStore pages, RemoteServers remoteServers) {
    super(pages, DocumentType.XSD, MIME.APPLICATION_XML.getMime(), remoteServers);
  }
}
