package es.uvigo.esei.dai.hybridserver;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import es.uvigo.esei.dai.hybridserver.webservice.HybridServerServiceImplementationTest;

@Suite
@SelectClasses({
  HybridServerServiceImplementationTest.class
})
public class Step7TestSuite {
}
