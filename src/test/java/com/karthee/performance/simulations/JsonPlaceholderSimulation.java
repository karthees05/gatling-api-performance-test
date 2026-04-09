package com.karthee.performance.simulations;

import com.karthee.performance.config.TestConfiguration;
import com.karthee.performance.core.HttpProtocolFactory;
import com.karthee.performance.core.InjectionProfileFactory;
import com.karthee.performance.journeys.ApiJourneys;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.scenario;

public class JsonPlaceholderSimulation extends Simulation {

  private static final TestConfiguration CONFIGURATION = TestConfiguration.load();

  private final HttpProtocolBuilder httpProtocol = HttpProtocolFactory.create(CONFIGURATION);

  private final ScenarioBuilder apiScenario =
      scenario("JSONPlaceholder end-to-end user journey")
          .during(CONFIGURATION.duration()).on(
              ApiJourneys.seedSessionData(),
              ApiJourneys.readOnlyJourney(),
              ApiJourneys.fullCrudJourney());

  {
    setUp(apiScenario.injectClosed(InjectionProfileFactory.create(CONFIGURATION))).protocols(httpProtocol);
  }
}
