package basicapp.back.config;

import igloo.loginmdc.annotation.LogExecutionContributor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BasicApplicationBackLoggerConfig {

  @Bean
  public LogExecutionContributor loginContributor() {
    return new LogExecutionContributor();
  }
}
