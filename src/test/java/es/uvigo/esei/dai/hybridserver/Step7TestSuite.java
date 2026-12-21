package es.uvigo.esei.dai.hybridserver;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import es.uvigo.esei.dai.hybridserver.webservice.HybridServerServiceImplementationTest;
import es.uvigo.esei.dai.hybridserver.webservice.RemoteServersIntegrationTest;

@Suite
@SelectClasses({
  HybridServerServiceImplementationTest.class,
  RemoteServersIntegrationTest.class
})
public class Step7TestSuite {
}
