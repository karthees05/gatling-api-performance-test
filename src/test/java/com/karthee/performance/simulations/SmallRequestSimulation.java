package com.karthee.performance.simulations;

import com.karthee.performance.config.TestConfiguration;
import com.karthee.performance.core.InjectionProfileFactory;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.pause;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class SmallRequestSimulation extends Simulation {

  private static final TestConfiguration CONFIGURATION = TestConfiguration.load();

  private final HttpProtocolBuilder httpProtocol =
      http.baseUrl(CONFIGURATION.environment().baseUrl())
          .disableCaching()
          .acceptHeader("application/json")
          .contentTypeHeader("application/json")
          .userAgentHeader("gatling-api-performance-test");

  private final ScenarioBuilder smallRequestScenario =
      scenario("Small request API check")
          .during(CONFIGURATION.duration()).on(
              exec(
                  http("get-single-post")
                      .get("/posts/1")
                      .check(status().is(200))
                      .check(jsonPath("$.id").is("1"))),
              pause(1));

  {
    setUp(smallRequestScenario.injectClosed(InjectionProfileFactory.create(CONFIGURATION)))
        .protocols(httpProtocol);
  }
}
