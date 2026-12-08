package igloo.loginmdc.servlet.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Optional;
import org.slf4j.MDC;

public class Log4jRequestIdFilter implements Filter {

  private static final String LOG4J_REQUEST_ID_FILTER_MAP_KEY = "request-id";

  private static final String LOG4J_SESSION_HASH_FILTER_MAP_KEY = "session-hash";

  private static final String REQUEST_ID_HEADER = "X-Request-Id";

  private static final String SESSION_HASH_HEADER = "X-Session-Hash";

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    if (request instanceof HttpServletRequest httpRequest) {
      Optional.ofNullable(httpRequest.getHeader(REQUEST_ID_HEADER))
          .ifPresent(requestId -> MDC.put(LOG4J_REQUEST_ID_FILTER_MAP_KEY, requestId));
      Optional.ofNullable(httpRequest.getHeader(SESSION_HASH_HEADER))
          .ifPresent(sessionHash -> MDC.put(LOG4J_SESSION_HASH_FILTER_MAP_KEY, sessionHash));
    }
    try {
      chain.doFilter(request, response);
    } finally {
      MDC.remove(LOG4J_REQUEST_ID_FILTER_MAP_KEY);
      MDC.remove(LOG4J_SESSION_HASH_FILTER_MAP_KEY);
    }
  }
}
