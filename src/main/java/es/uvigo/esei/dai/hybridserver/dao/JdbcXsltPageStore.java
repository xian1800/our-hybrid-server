package es.uvigo.esei.dai.hybridserver.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class JdbcXsltPageStore implements XsltPageStore {
  private final String url;
  private final String user;
  private final String password;

  public JdbcXsltPageStore(String url, String user, String password) {
    this.url = Objects.requireNonNull(url, "url");
    this.user = Objects.requireNonNull(user, "user");
    this.password = Objects.requireNonNull(password, "password");
  }

  @Override
  public List<String> listUuids() throws SQLException {
    final List<String> uuids = new ArrayList<>();

    try (
      Connection connection = DriverManager.getConnection(this.url, this.user, this.password);
      PreparedStatement statement = connection.prepareStatement("SELECT uuid FROM XSLT");
      ResultSet results = statement.executeQuery()
    ) {
      while (results.next())
        uuids.add(results.getString("uuid"));
    }

    return uuids;
  }

  @Override
  public Optional<String> findContent(String uuid) throws SQLException {
    try (
      Connection connection = DriverManager.getConnection(this.url, this.user, this.password);
      PreparedStatement statement = connection.prepareStatement("SELECT content FROM XSLT WHERE uuid = ?")
    ) {
      statement.setString(1, uuid);

      try (ResultSet results = statement.executeQuery()) {
        return results.next() ? Optional.of(results.getString("content")) : Optional.empty();
      }
    }
  }

  @Override
  public Optional<String> findXsdUuid(String uuid) throws SQLException {
    try (
      Connection connection = DriverManager.getConnection(this.url, this.user, this.password);
      PreparedStatement statement = connection.prepareStatement("SELECT xsd FROM XSLT WHERE uuid = ?")
    ) {
      statement.setString(1, uuid);

      try (ResultSet results = statement.executeQuery()) {
        return results.next() ? Optional.of(results.getString("xsd")) : Optional.empty();
      }
    }
  }

  @Override
  public List<String> listXsd() throws SQLException {
    final List<String> uuids = new ArrayList<>();

    try (
      Connection connection = DriverManager.getConnection(this.url, this.user, this.password);
      PreparedStatement statement = connection.prepareStatement("SELECT xsd FROM XSLT");
      ResultSet results = statement.executeQuery()
    ) {
      while (results.next())
        uuids.add(results.getString("xsd"));
    }

    return uuids;
  }

  @Override
  public void insert(String uuid, String content) throws SQLException {
    throw new IllegalArgumentException("An XSD UUID is required to store an XSLT document");
  }

  @Override
  public void insert(String uuid, String content, String xsdUuid) throws SQLException {
    try (
      Connection connection = DriverManager.getConnection(this.url, this.user, this.password);
      PreparedStatement statement = connection.prepareStatement(
        "INSERT INTO XSLT (uuid, content, xsd) VALUES (?, ?, ?)"
      )
    ) {
      statement.setString(1, uuid);
      statement.setString(2, content);
      statement.setString(3, xsdUuid);
      final int insertedRows = statement.executeUpdate();
      if (insertedRows != 1)
        throw new SQLException("Expected to insert one XSLT page, but inserted " + insertedRows);
    }
  }

  @Override
  public boolean delete(String uuid) throws SQLException {
    try (
      Connection connection = DriverManager.getConnection(this.url, this.user, this.password);
      PreparedStatement statement = connection.prepareStatement("DELETE FROM XSLT WHERE uuid = ?")
    ) {
      statement.setString(1, uuid);
      return statement.executeUpdate() > 0;
    }
  }
}
