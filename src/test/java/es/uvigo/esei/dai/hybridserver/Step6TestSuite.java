package es.uvigo.esei.dai.hybridserver;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import es.uvigo.esei.dai.hybridserver.step6.InvalidXMLConfigurationLoaderTest;
import es.uvigo.esei.dai.hybridserver.step6.XMLConfigurationLoaderTest;
import es.uvigo.esei.dai.hybridserver.step6.ConfigurationXSLTTest;

@Suite
@SelectClasses({
  XMLConfigurationLoaderTest.class,
  InvalidXMLConfigurationLoaderTest.class,
  ConfigurationXSLTTest.class
})
public class Step6TestSuite {
}
