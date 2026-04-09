package com.karthee.performance.simulations;

import com.karthee.performance.config.TestConfiguration;
import com.karthee.performance.core.HttpProtocolFactory;
import com.karthee.performance.core.InjectionProfileFactory;
import com.karthee.performance.journeys.ApiJourneys;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.scenario;

public class SmallRequestSimulation extends Simulation {

  private static final TestConfiguration CONFIGURATION = TestConfiguration.load();

  private final HttpProtocolBuilder httpProtocol = HttpProtocolFactory.create(CONFIGURATION);

  private final ScenarioBuilder smallRequestScenario =
      scenario("Small request API check")
          .during(CONFIGURATION.duration()).on(ApiJourneys.lightweightGetJourney());

  {
    setUp(smallRequestScenario.injectClosed(InjectionProfileFactory.create(CONFIGURATION)))
        .protocols(httpProtocol);
  }
}
