package com.karthee.performance.simulations;

import com.karthee.performance.config.TestConfiguration;
import com.karthee.performance.core.InjectionProfileFactory;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.util.concurrent.ThreadLocalRandom;

import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.pause;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class JsonPlaceholderSimulation extends Simulation {

  private static final TestConfiguration CONFIGURATION = TestConfiguration.load();

  private final HttpProtocolBuilder httpProtocol =
      http.baseUrl(CONFIGURATION.environment().baseUrl())
          .disableCaching()
          .acceptHeader("application/json")
          .contentTypeHeader("application/json")
          .userAgentHeader("gatling-api-performance-test");

  private final ScenarioBuilder apiScenario =
      scenario("JSONPlaceholder API journey")
          .during(CONFIGURATION.duration()).on(
              exec(
                  session ->
                      session
                          .set("postId", ThreadLocalRandom.current().nextInt(1, 101))
                          .set("userId", ThreadLocalRandom.current().nextInt(1, 11))),
              pause(1),
              exec(
                  http("list-posts")
                      .get("/posts")
                      .check(status().is(200))),
              pause(1),
              exec(
                  http("get-post-by-id")
                      .get("/posts/#{postId}")
                      .check(status().is(200))
                      .check(jsonPath("$.id").exists())),
              pause(1),
              exec(
                  http("list-comments-for-post")
                      .get("/posts/#{postId}/comments")
                      .check(status().is(200))),
              pause(1),
              exec(
                  http("create-post")
                      .post("/posts")
                      .body(
                          StringBody(
                              """
                              {
                                "title": "load-test-post",
                                "body": "created by Gatling",
                                "userId": #{userId}
                              }
                              """))
                      .check(status().in(200, 201))
                      .check(jsonPath("$.id").exists())),
              pause(1));

  {
    setUp(apiScenario.injectClosed(InjectionProfileFactory.create(CONFIGURATION))).protocols(httpProtocol);
  }
}
