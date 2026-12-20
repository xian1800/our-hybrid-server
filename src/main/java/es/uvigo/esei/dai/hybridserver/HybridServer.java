/**
 *  HybridServer
 *  Copyright (C) 2025 Miguel Reboiro-Jato
 *  
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *  
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *  
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package es.uvigo.esei.dai.hybridserver;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import es.uvigo.esei.dai.hybridserver.dao.HtmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.JdbcHtmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.JdbcXmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.JdbcXsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.JdbcXsltPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XmlPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsdPageStore;
import es.uvigo.esei.dai.hybridserver.dao.XsltPageStore;
import es.uvigo.esei.dai.hybridserver.html.HTMLController;
import es.uvigo.esei.dai.hybridserver.http.DocumentController;
import es.uvigo.esei.dai.hybridserver.http.HTTPParseException;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequest;
import es.uvigo.esei.dai.hybridserver.http.HTTPRequestMethod;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponse;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponseStatus;
import es.uvigo.esei.dai.hybridserver.webservice.HybridServerService;
import es.uvigo.esei.dai.hybridserver.webservice.HybridServerServiceImplementation;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServers;
import es.uvigo.esei.dai.hybridserver.xml.XMLController;
import es.uvigo.esei.dai.hybridserver.xsd.XSDController;
import es.uvigo.esei.dai.hybridserver.xslt.XSLTController;
import jakarta.xml.ws.Endpoint;

public class HybridServer implements AutoCloseable {
  private static final int DEFAULT_SERVICE_PORT = 8888;
  private static final int DEFAULT_NUM_CLIENTS = 50;
  private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/hstestdb";
  private static final String DEFAULT_DB_USER = "hsdb";
  private static final String DEFAULT_DB_PASSWORD = "hsdbpass";

  private final int servicePort;
  private final int numClients;
  private final String webServiceURL;
  private final DocumentController htmlController;
  private final DocumentController xmlController;
  private final DocumentController xsdController;
  private final XSLTController xsltController;
  private final HybridServerService webService;
  private Endpoint endpoint;
  private volatile ServerSocket serverSocket;
  private Thread serverThread;
  private ExecutorService clientPool;
  private volatile boolean stop;

  public HybridServer() {
    this(defaultProperties());
  }

  public HybridServer(Properties properties) {
    this(readConfiguration(properties));
  }

  public HybridServer(Configuration configuration) {
    this(settingsFrom(configuration));
  }

  private HybridServer(ServerSettings configuration) {
    this.servicePort = configuration.port;
    this.numClients = configuration.numClients;
    this.webServiceURL = configuration.webServiceURL;
    final HtmlPageStore htmlPages = new JdbcHtmlPageStore(configuration.dbUrl, configuration.dbUser, configuration.dbPassword);
    final XmlPageStore xmlPages = new JdbcXmlPageStore(configuration.dbUrl, configuration.dbUser, configuration.dbPassword);
    final XsdPageStore xsdPages = new JdbcXsdPageStore(configuration.dbUrl, configuration.dbUser, configuration.dbPassword);
    final XsltPageStore xsltPages = new JdbcXsltPageStore(configuration.dbUrl, configuration.dbUser, configuration.dbPassword);
    final RemoteServers remoteServers = new RemoteServers(configuration.servers);
    this.htmlController = new HTMLController(htmlPages, remoteServers);
    this.xmlController = new XMLController(xmlPages, xsltPages, xsdPages, remoteServers);
    this.xsdController = new XSDController(xsdPages, remoteServers);
    this.xsltController = new XSLTController(xsltPages, xsdPages, remoteServers);
    this.webService = new HybridServerServiceImplementation(htmlPages, xmlPages, xsdPages, xsltPages);
  }

  public int getPort() {
    return this.servicePort;
  }

  public void start() {
    if (this.webServiceURL != null)
      this.endpoint = Endpoint.publish(this.webServiceURL, this.webService);

    this.stop = false;
    this.clientPool = Executors.newFixedThreadPool(this.numClients);
    this.serverThread = new Thread(this::acceptClients);
    this.serverThread.start();
  }

  private void acceptClients() {
    try (ServerSocket serverSocket = new ServerSocket(this.servicePort)) {
      this.serverSocket = serverSocket;

      while (!this.stop) {
        final Socket socket = serverSocket.accept();
        this.clientPool.execute(() -> this.handleClient(socket));
      }
    } catch (IOException e) {
      if (!this.stop)
        e.printStackTrace();
    } finally {
      this.serverSocket = null;
    }
  }

  private void handleClient(Socket socket) {
    try (Socket clientSocket = socket) {
      HTTPResponse response;

      try {
        final HTTPRequest request = new HTTPRequest(
          clientSocket.getInputStream()
        );
        response = this.createResponse(request);
      } catch (HTTPParseException | NumberFormatException e) {
        response = this.createErrorResponse(HTTPResponseStatus.S400);
      } catch (Exception e) {
        e.printStackTrace();
        response = this.createErrorResponse(HTTPResponseStatus.S500);
      }

      try (Writer writer = new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8)) {
        response.print(writer);
        writer.flush();
      }
    } catch (IOException e) {
      if (!this.stop)
        e.printStackTrace();
    }
  }

  private HTTPResponse createErrorResponse(HTTPResponseStatus status) {
    final HTTPResponse response = new HTTPResponse();
    response.setStatus(status);
    return response;
  }

  @Override
  public void close() {
    if (this.endpoint != null) {
      this.endpoint.stop();
      this.endpoint = null;
    }

    if (this.serverThread == null)
      return;

    this.stop = true;

    try {
      final ServerSocket serverSocket = this.serverSocket;
      if (serverSocket != null)
        serverSocket.close();
      this.serverThread.join();
      this.clientPool.shutdown();
      this.clientPool.awaitTermination(Long.MAX_VALUE, TimeUnit.DAYS);
    } catch (InterruptedException e) {
      this.clientPool.shutdownNow();
      Thread.currentThread().interrupt();
      throw new RuntimeException(e);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    this.serverThread = null;
    this.serverSocket = null;
    this.clientPool = null;
  }

  private HTTPResponse createResponse(HTTPRequest request) throws SQLException {
    final HTTPResponse response = new HTTPResponse();
    final String resourceName = request.getResourceName();

    if (request.getMethod() == HTTPRequestMethod.GET && resourceName.isEmpty()) {
      response.setContent(
        "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"><title>Hybrid Server</title></head>"
          + "<body><h1>Hybrid Server</h1><p>Authors: Lucía Furong Fleischer González, Xián González Pavón</p>"
          + "<p><a href=\"/html\">List of HTML pages</a></p></body></html>"
      );
      response.putParameter("Content-Type", "text/html");
    } else if (resourceName.equals("html")) {
      return this.htmlController.handle(request);
    } else if (resourceName.equals("xml")) {
      return this.xmlController.handle(request);
    } else if (resourceName.equals("xsd")) {
      return this.xsdController.handle(request);
    } else if (resourceName.equals("xslt")) {
      return this.xsltController.handle(request);
    } else {
      response.setStatus(HTTPResponseStatus.S400);
    }

    return response;
  }

  private static Properties defaultProperties() {
    final Properties properties = new Properties();
    properties.setProperty("port", Integer.toString(DEFAULT_SERVICE_PORT));
    properties.setProperty("numClients", Integer.toString(DEFAULT_NUM_CLIENTS));
    properties.setProperty("db.url", DEFAULT_DB_URL);
    properties.setProperty("db.user", DEFAULT_DB_USER);
    properties.setProperty("db.password", DEFAULT_DB_PASSWORD);
    return properties;
  }

  private static ServerSettings readConfiguration(Properties overrides) {
    final Properties properties = defaultProperties();
    properties.putAll(Objects.requireNonNull(overrides, "properties"));

    final int port = parseInteger(properties, "port");
    final int numClients = parseInteger(properties, "numClients");

    if (port < 1 || port > 65535)
      throw new IllegalArgumentException("Configuration property 'port' must be between 1 and 65535");

    if (numClients < 1)
      throw new IllegalArgumentException("Configuration property 'numClients' must be greater than 0");

    return new ServerSettings(
      port,
      numClients,
      requireProperty(properties, "db.url"),
      requireProperty(properties, "db.user"),
      properties.getProperty("db.password"),
      null,
      List.of()
    );
  }

  private static ServerSettings settingsFrom(Configuration configuration) {
    Objects.requireNonNull(configuration, "configuration");
    final int port = configuration.getHttpPort();
    final int numClients = configuration.getNumClients();

    if (port < 1 || port > 65535)
      throw new IllegalArgumentException("Configuration property 'httpPort' must be between 1 and 65535");

    if (numClients < 1)
      throw new IllegalArgumentException("Configuration property 'numClients' must be greater than 0");

    return new ServerSettings(
      port,
      numClients,
      requireValue(configuration.getDbURL(), "db.url"),
      requireValue(configuration.getDbUser(), "db.user"),
      configuration.getDbPassword(),
      configuration.getWebServiceURL(),
      configuration.getServers() == null ? List.of() : configuration.getServers()
    );
  }

  private static String requireValue(String value, String property) {
    if (value == null || value.trim().isEmpty())
      throw new IllegalArgumentException("Configuration property '" + property + "' must not be empty");

    return value.trim();
  }

  private static int parseInteger(Properties properties, String key) {
    try {
      return Integer.parseInt(requireProperty(properties, key));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Configuration property '" + key + "' must be an integer", e);
    }
  }

  private static String requireProperty(Properties properties, String key) {
    final String value = properties.getProperty(key);

    if (value == null || value.trim().isEmpty())
      throw new IllegalArgumentException("Configuration property '" + key + "' must not be empty");

    return value.trim();
  }

  private static final class ServerSettings {
    private final int port;
    private final int numClients;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final String webServiceURL;
    private final List<ServerConfiguration> servers;

    private ServerSettings(
      int port, int numClients, String dbUrl, String dbUser, String dbPassword,
      String webServiceURL, List<ServerConfiguration> servers
    ) {
      this.port = port;
      this.numClients = numClients;
      this.dbUrl = dbUrl;
      this.dbUser = dbUser;
      this.dbPassword = dbPassword;
      this.webServiceURL = webServiceURL == null || webServiceURL.isBlank() ? null : webServiceURL.trim();
      this.servers = servers;
    }
  }
}
