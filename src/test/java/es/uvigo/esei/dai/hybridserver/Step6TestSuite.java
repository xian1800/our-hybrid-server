package es.uvigo.esei.dai.hybridserver;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import es.uvigo.esei.dai.hybridserver.xml.XMLControllerTest;
import es.uvigo.esei.dai.hybridserver.step6.InvalidXMLConfigurationLoaderTest;
import es.uvigo.esei.dai.hybridserver.step6.XMLConfigurationLoaderTest;
import es.uvigo.esei.dai.hybridserver.step6.ConfigurationXSLTTest;

@Suite
@SelectClasses({
  XMLConfigurationLoaderTest.class,
  InvalidXMLConfigurationLoaderTest.class,
  ConfigurationXSLTTest.class,
  LauncherTest.class,
  XMLControllerTest.class
})
public class Step6TestSuite {
}
