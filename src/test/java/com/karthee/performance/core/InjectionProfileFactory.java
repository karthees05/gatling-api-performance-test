package com.karthee.performance.core;

import com.karthee.performance.config.LoadProfile;
import com.karthee.performance.config.TestConfiguration;
import io.gatling.javaapi.core.ClosedInjectionStep;
import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.constantConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.rampConcurrentUsers;

public final class InjectionProfileFactory {

  private InjectionProfileFactory() {
  }

  public static ClosedInjectionStep[] create(TestConfiguration configuration) {
    int users = configuration.users();
    Duration duration = configuration.duration();
    LoadProfile profile = configuration.loadProfile();

    return switch (profile) {
      case FIXED -> new ClosedInjectionStep[] {
          constantConcurrentUsers(users).during(duration)
      };
      case RAMP_UP -> new ClosedInjectionStep[] {
          rampConcurrentUsers(1).to(users).during(duration)
      };
      case SPIKE -> spike(users, duration);
      case PEAK -> peak(users, duration);
    };
  }

  private static ClosedInjectionStep[] spike(int users, Duration duration) {
    long totalSeconds = Math.max(duration.getSeconds(), 3);
    Duration quiet = Duration.ofSeconds(Math.max(1, Math.round(totalSeconds * 0.40)));
    Duration surge = Duration.ofSeconds(Math.max(1, Math.round(totalSeconds * 0.10)));
    Duration hold = Duration.ofSeconds(Math.max(1, totalSeconds - quiet.getSeconds() - surge.getSeconds()));

    return new ClosedInjectionStep[] {
        constantConcurrentUsers(0).during(quiet),
        rampConcurrentUsers(1).to(users).during(surge),
        constantConcurrentUsers(users).during(hold)
    };
  }

  private static ClosedInjectionStep[] peak(int users, Duration duration) {
    long totalSeconds = Math.max(duration.getSeconds(), 3);
    Duration rampUp = Duration.ofSeconds(Math.max(1, Math.round(totalSeconds * 0.30)));
    Duration hold = Duration.ofSeconds(Math.max(1, Math.round(totalSeconds * 0.40)));
    Duration rampDown =
        Duration.ofSeconds(Math.max(1, totalSeconds - rampUp.getSeconds() - hold.getSeconds()));

    return new ClosedInjectionStep[] {
        rampConcurrentUsers(1).to(users).during(rampUp),
        constantConcurrentUsers(users).during(hold),
        rampConcurrentUsers(users).to(1).during(rampDown)
    };
  }
}
