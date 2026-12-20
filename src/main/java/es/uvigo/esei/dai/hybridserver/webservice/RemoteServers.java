package es.uvigo.esei.dai.hybridserver.webservice;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import javax.xml.namespace.QName;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;

public class RemoteServers {
  private static final int TIMEOUT_MILLIS = 2000;

  private final List<ServerConfiguration> servers;

  public RemoteServers(List<ServerConfiguration> servers) {
    this.servers = servers == null ? List.of() : List.copyOf(servers);
  }

  public static RemoteServers none() {
    return new RemoteServers(List.of());
  }

  public static HybridServerService connect(ServerConfiguration server) throws Exception {
    final URL wsdl = URI.create(server.getWsdl()).toURL();
    final QName serviceName = new QName(server.getNamespace(), server.getService());
    final Service service = Service.create(wsdl, serviceName);
    final HybridServerService port = service.getPort(HybridServerService.class);
    final Map<String, Object> context = ((BindingProvider) port).getRequestContext();
    context.put("com.sun.xml.ws.connect.timeout", TIMEOUT_MILLIS);
    context.put("com.sun.xml.ws.request.timeout", TIMEOUT_MILLIS);
    return port;
  }

  public List<RemoteListing> listUuids(DocumentType type) {
    final List<RemoteListing> listings = new ArrayList<>();

    for (ServerConfiguration server : this.servers) {
      ask(server, service -> Optional.ofNullable(type.listUuids(service)).orElse(new String[0])).ifPresent(uuids ->
        listings.add(new RemoteListing(server.getName(), server.getHttpAddress(), Arrays.asList(uuids)))
      );
    }

    return listings;
  }

  public Optional<String> findContent(DocumentType type, String uuid) {
    return askFirst(service -> type.findContent(service, uuid));
  }

  public Optional<String> findXsdUuidForXslt(String xsltUuid) {
    return askFirst(service -> service.getXsdUuidForXslt(xsltUuid));
  }

  private <T> Optional<T> askFirst(Function<HybridServerService, T> query) {
    for (ServerConfiguration server : this.servers) {
      final Optional<T> answer = ask(server, query);

      if (answer.isPresent())
        return answer;
    }

    return Optional.empty();
  }

  private static <T> Optional<T> ask(ServerConfiguration server, Function<HybridServerService, T> query) {
    try {
      return Optional.ofNullable(query.apply(connect(server)));
    } catch (Exception e) {
      System.err.println("Server '" + server.getName() + "' is not available: " + e.getMessage());
      return Optional.empty();
    }
  }

  public static final class RemoteListing {
    private final String serverName;
    private final String httpAddress;
    private final List<String> uuids;

    public RemoteListing(String serverName, String httpAddress, List<String> uuids) {
      this.serverName = serverName;
      this.httpAddress = httpAddress;
      this.uuids = List.copyOf(uuids);
    }

    public String getServerName() {
      return this.serverName;
    }

    public String getHttpAddress() {
      return this.httpAddress;
    }

    public List<String> getUuids() {
      return this.uuids;
    }
  }
}
