package es.uvigo.esei.dai.hybridserver.html;

import es.uvigo.esei.dai.hybridserver.dao.HtmlPageStore;
import es.uvigo.esei.dai.hybridserver.http.DocumentController;
import es.uvigo.esei.dai.hybridserver.http.MIME;
import es.uvigo.esei.dai.hybridserver.webservice.DocumentType;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServers;

public final class HTMLController extends DocumentController {
  public HTMLController(HtmlPageStore pages) {
    this(pages, RemoteServers.none());
  }

  public HTMLController(HtmlPageStore pages, RemoteServers remoteServers) {
    super(pages, DocumentType.HTML, MIME.TEXT_HTML.getMime(), remoteServers);
  }
}
