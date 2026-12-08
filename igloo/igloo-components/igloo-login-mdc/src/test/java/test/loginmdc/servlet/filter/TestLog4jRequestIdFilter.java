package test.loginmdc.servlet.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import igloo.loginmdc.servlet.filter.Log4jRequestIdFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TestLog4jRequestIdFilter {

  private final Log4jRequestIdFilter log4jRequestIdFilter = new Log4jRequestIdFilter();

  @Test
  void testDoFilter_Ok() throws IOException, ServletException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("X-Request-Id", "aZ3x-request-id");
    request.addHeader("X-Session-Hash", "0123456789abcdef0123456789abcdef01234567");
    Map<String, String> mdcInChain = new HashMap<>();
    FilterChain chain = (_, _) -> mdcInChain.putAll(MDC.getCopyOfContextMap());

    log4jRequestIdFilter.doFilter(request, new MockHttpServletResponse(), chain);

    assertThat(mdcInChain)
        .containsEntry("request-id", "aZ3x-request-id")
        .containsEntry("session-hash", "0123456789abcdef0123456789abcdef01234567");
    assertThat(MDC.get("request-id")).isNull();
    assertThat(MDC.get("session-hash")).isNull();
  }

  @Test
  void testDoFilter_RequestIdNull() throws IOException, ServletException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("X-Session-Hash", "0123456789abcdef0123456789abcdef01234567");
    Map<String, String> mdcInChain = new HashMap<>();
    FilterChain chain = (_, _) -> mdcInChain.putAll(MDC.getCopyOfContextMap());

    log4jRequestIdFilter.doFilter(request, new MockHttpServletResponse(), chain);

    assertThat(mdcInChain)
        .doesNotContainKey("request-id")
        .containsEntry("session-hash", "0123456789abcdef0123456789abcdef01234567");
  }

  @Test
  void testDoFilter_SessionHashNull() throws IOException, ServletException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("X-Request-Id", "aZ3x-request-id");
    Map<String, String> mdcInChain = new HashMap<>();
    FilterChain chain = (_, _) -> mdcInChain.putAll(MDC.getCopyOfContextMap());

    log4jRequestIdFilter.doFilter(request, new MockHttpServletResponse(), chain);

    assertThat(mdcInChain)
        .containsEntry("request-id", "aZ3x-request-id")
        .doesNotContainKey("session-hash");
  }

  @Test
  void testDoFilter_ChainServletException() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("X-Request-Id", "aZ3x-request-id");
    request.addHeader("X-Session-Hash", "0123456789abcdef0123456789abcdef01234567");
    FilterChain chain =
        (_, _) -> {
          throw new ServletException("chain error");
        };

    assertThatThrownBy(
            () -> log4jRequestIdFilter.doFilter(request, new MockHttpServletResponse(), chain))
        .isInstanceOf(ServletException.class);

    assertThat(MDC.get("request-id")).isNull();
    assertThat(MDC.get("session-hash")).isNull();
  }
}
