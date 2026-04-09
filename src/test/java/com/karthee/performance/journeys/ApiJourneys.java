package com.karthee.performance.journeys;

import io.gatling.javaapi.core.ChainBuilder;

import java.util.concurrent.ThreadLocalRandom;

import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.pause;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public final class ApiJourneys {

  private ApiJourneys() {
  }

  public static ChainBuilder seedSessionData() {
    return exec(
        session ->
            session
                .set("postId", ThreadLocalRandom.current().nextInt(1, 101))
                .set("userId", ThreadLocalRandom.current().nextInt(1, 11)));
  }

  public static ChainBuilder readOnlyJourney() {
    return exec(
            http("list-posts")
                .get("/posts")
                .check(status().is(200)))
        .pause(1)
        .exec(
            http("get-post-by-id")
                .get("/posts/#{postId}")
                .check(status().is(200))
                .check(jsonPath("$.id").exists()))
        .pause(1)
        .exec(
            http("list-comments-for-post")
                .get("/posts/#{postId}/comments")
                .check(status().is(200)));
  }

  public static ChainBuilder fullCrudJourney() {
    return exec(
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
                .check(jsonPath("$.id").saveAs("createdPostId")))
        .pause(1)
        .exec(
            http("update-post")
                .put("/posts/#{createdPostId}")
                .body(
                    StringBody(
                        """
                        {
                          "id": #{createdPostId},
                          "title": "updated-load-test-post",
                          "body": "updated by Gatling",
                          "userId": #{userId}
                        }
                        """))
                .check(status().is(200)))
        .pause(1)
        .exec(
            http("patch-post")
                .patch("/posts/#{createdPostId}")
                .body(
                    StringBody(
                        """
                        {
                          "title": "patched-load-test-post"
                        }
                        """))
                .check(status().is(200)))
        .pause(1)
        .exec(
            http("delete-post")
                .delete("/posts/#{createdPostId}")
                .check(status().in(200, 202)));
  }

  public static ChainBuilder lightweightGetJourney() {
    return exec(
            http("get-single-post")
                .get("/posts/1")
                .check(status().is(200))
                .check(jsonPath("$.id").is("1")))
        .pause(1);
  }
}
