package es.uvigo.esei.dai.hybridserver.http;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import es.uvigo.esei.dai.hybridserver.dao.DocumentPageStore;
import es.uvigo.esei.dai.hybridserver.webservice.DocumentType;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServers;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServers.RemoteListing;

public class DocumentController {
  protected final DocumentPageStore pages;
  protected final RemoteServers remoteServers;
  protected final DocumentType type;
  private final String resourceName;
  private final String contentType;

  public DocumentController(DocumentPageStore pages, DocumentType type, String contentType) {
    this(pages, type, contentType, RemoteServers.none());
  }

  public DocumentController(
    DocumentPageStore pages, DocumentType type, String contentType, RemoteServers remoteServers
  ) {
    this.pages = pages;
    this.type = type;
    this.resourceName = type.getResourceName();
    this.contentType = contentType;
    this.remoteServers = remoteServers == null ? RemoteServers.none() : remoteServers;
  }

  public HTTPResponse handle(HTTPRequest request) throws SQLException {
    final HTTPResponse response = new HTTPResponse();

    if (request.getMethod() == HTTPRequestMethod.GET) {
      final String uuid = request.getResourceParameters().get("uuid");

      if (uuid == null) {
        response.setContent(this.createListPage());
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
      } else {
        final Optional<String> content = this.findContent(uuid);

        if (content.isPresent()) {
          response.setContent(content.get());
          response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), this.contentType);
        } else {
          response.setStatus(HTTPResponseStatus.S404);
        }
      }
    } else if (request.getMethod() == HTTPRequestMethod.POST) {
      this.createPostResponse(request, response);
    } else if (request.getMethod() == HTTPRequestMethod.DELETE) {
      final String uuid = request.getResourceParameters().get("uuid");

      if (uuid == null || !this.pages.delete(uuid)) {
        response.setStatus(HTTPResponseStatus.S404);
      } else {
        response.setContent("<html><body><p>Document deleted successfully.</p></body></html>");
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
      }
    } else {
      response.setStatus(HTTPResponseStatus.S400);
    }

    return response;
  }

  protected Optional<String> findContent(String uuid) throws SQLException {
    final Optional<String> local = this.pages.findContent(uuid);

    return local.isPresent() ? local : this.remoteServers.findContent(this.type, uuid);
  }

  private String createListPage() throws SQLException {
    final StringBuilder content = new StringBuilder(
      "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"><title>Document pages</title></head>"
        + "<body><h1>Document pages</h1>"
    );

    content.append("<h2>Local server</h2>");
    appendList(content, "", this.pages.listUuids());

    for (RemoteListing listing : this.remoteServers.listUuids(this.type)) {
      content.append("<h2>").append(escape(listing.getServerName())).append("</h2>");
      appendList(content, withTrailingSlash(listing.getHttpAddress()), listing.getUuids());
    }

    return content.append("</body></html>").toString();
  }

  private void appendList(StringBuilder content, String baseAddress, List<String> uuids) {
    content.append("<ul>");

    for (String uuid : uuids) {
      content.append("<li><a href=\"").append(escape(baseAddress)).append(this.resourceName)
        .append("?uuid=").append(uuid).append("\">").append(uuid).append("</a></li>");
    }

    content.append("</ul>");
  }

  private static String withTrailingSlash(String address) {
    return address.endsWith("/") ? address : address + "/";
  }

  private static String escape(String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
  }

  protected void createPostResponse(HTTPRequest request, HTTPResponse response) throws SQLException {
    final Map<String, String> parameters = request.getResourceParameters();

    if (!parameters.containsKey(this.resourceName)
      || !parameters.keySet().stream()
        .allMatch(parameter -> parameter.equals(this.resourceName) || parameter.equals("uuid"))) {
      response.setStatus(HTTPResponseStatus.S400);
      return;
    }

    final String uuid = UUID.randomUUID().toString();
    this.pages.insert(uuid, parameters.get(this.resourceName));
    setCreatedResponse(response, this.resourceName, uuid);
  }

  protected static void setCreatedResponse(HTTPResponse response, String resourceName, String uuid) {
    response.setContent(
      "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"><title>Document created</title></head>"
        + "<body><p><a href=\"" + resourceName + "?uuid=" + uuid + "\">" + uuid + "</a></p></body></html>"
    );
    response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
  }
}
