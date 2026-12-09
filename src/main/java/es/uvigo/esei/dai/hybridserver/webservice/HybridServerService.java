package es.uvigo.esei.dai.hybridserver.webservice;

import java.sql.SQLException;

public interface HybridServerService {
  String[] getHtmlUuids() throws SQLException;

  String[] getXmlUuids() throws SQLException;

  String[] getXsdUuids() throws SQLException;

  String[] getXsltUuids() throws SQLException;

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  String getHtmlContent(String uuid) throws SQLException;

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  String getXmlContent(String uuid) throws SQLException;

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  String getXsdContent(String uuid) throws SQLException;

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  String getXsltContent(String uuid) throws SQLException;

  /**
   * @return the associated XSD UUID, or {@code null} if there is no XSLT with that UUID
   */
  String getXsdUuidForXslt(String xsltUuid) throws SQLException;
}
