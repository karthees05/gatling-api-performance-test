package com.karthee.performance.core;

import com.karthee.performance.config.TestConfiguration;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.http.HttpDsl.http;

public final class HttpProtocolFactory {

  private HttpProtocolFactory() {
  }

  public static HttpProtocolBuilder create(TestConfiguration configuration) {
    return http.baseUrl(configuration.environment().baseUrl())
        .disableCaching()
        .acceptHeader("application/json")
        .contentTypeHeader("application/json")
        .userAgentHeader("gatling-api-performance-test");
  }
}
