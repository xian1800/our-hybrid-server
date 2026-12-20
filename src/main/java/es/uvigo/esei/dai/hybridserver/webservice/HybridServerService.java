package es.uvigo.esei.dai.hybridserver.webservice;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(
  name = "HybridServerService",
  targetNamespace = "http://hybridserver.dai.esei.uvigo.es/"
)
public interface HybridServerService {
  @WebMethod
  String[] getHtmlUuids();

  @WebMethod
  String[] getXmlUuids();

  @WebMethod
  String[] getXsdUuids();

  @WebMethod
  String[] getXsltUuids();

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  @WebMethod
  String getHtmlContent(@WebParam(name = "uuid") String uuid);

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  @WebMethod
  String getXmlContent(@WebParam(name = "uuid") String uuid);

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  @WebMethod
  String getXsdContent(@WebParam(name = "uuid") String uuid);

  /**
   * @return the document content, or {@code null} if there is no document with that UUID
   */
  @WebMethod
  String getXsltContent(@WebParam(name = "uuid") String uuid);

  /**
   * @return the associated XSD UUID, or {@code null} if there is no XSLT with that UUID
   */
  @WebMethod
  String getXsdUuidForXslt(@WebParam(name = "xsltUuid") String xsltUuid);
}
