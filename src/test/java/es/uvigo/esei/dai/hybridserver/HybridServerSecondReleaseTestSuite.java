package es.uvigo.esei.dai.hybridserver;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
  Step1TestSuite.class,
  Step3TestSuite.class,
  Step4TestSuite.class,
  Step6TestSuite.class,
  Step7TestSuite.class
})
public class HybridServerSecondReleaseTestSuite {
}
