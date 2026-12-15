package igloo.wicket.request.cycle;

import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.wicket.core.request.handler.BookmarkablePageRequestHandler;
import org.apache.wicket.core.request.handler.IPageClassRequestHandler;
import org.apache.wicket.core.request.handler.PageProvider;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.cycle.IRequestCycleListener;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.request.mapper.parameter.INamedParameters;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Puts the normalized url of the requested page in the {@link MDC}, e.g. <code>/user/{id}</code>
 * for <code>/user/12</code>, so that logs can be filtered by page whatever the parameter values.
 */
public class MdcRequestCycleListener implements IRequestCycleListener {

  public static final String MDC_URL_NORMALIZE_KEY = "url-normalize";

  private static final Logger LOGGER = LoggerFactory.getLogger(MdcRequestCycleListener.class);

  /**
   * A single request can chain several handlers (e.g. a form submit followed by a setResponsePage),
   * and this method is called for each of them. The {@link MDC} is only set once, so it keeps the
   * page targeted by the request url, not the page it ends up rendering.
   *
   * <p>Steps:
   *
   * <ol>
   *   <li>Do nothing if the {@link MDC} is already set or if the handler does not target a page.
   *   <li>Take the parameters read from the url path and replace each value by its name (id=12
   *       becomes id={id}).
   *   <li>Ask Wicket for the url of the page with these parameters, as it does for a link.
   *   <li>Join the segments of this url with slashes and put the result in the {@link MDC}.
   * </ol>
   */
  @Override
  public void onRequestHandlerResolved(RequestCycle cycle, IRequestHandler handler) {
    try {
      if (MDC.get(MDC_URL_NORMALIZE_KEY) == null
          && handler instanceof IPageClassRequestHandler pageClassRequestHandler) {
        // Keep only the parameters read from the url path and replace each value by its name
        // (id=12 becomes id={id}).
        PageParameters placeholders =
            Optional.ofNullable(pageClassRequestHandler.getPageParameters()).stream()
                .flatMap(
                    parameters -> parameters.getAllNamedByType(INamedParameters.Type.PATH).stream())
                .collect(
                    PageParameters::new,
                    (parameters, pair) ->
                        parameters.add(pair.getKey(), "{%s}".formatted(pair.getKey())),
                    PageParameters::mergeWith);
        // Wicket is then used to generate the url of the page from its class and the normalized
        // parameters (/wicket/bookmarkable/<class name> if the page is not mounted).
        MDC.put(
            MDC_URL_NORMALIZE_KEY,
            cycle
                .mapUrlFor(
                    new BookmarkablePageRequestHandler(
                        new PageProvider(pageClassRequestHandler.getPageClass(), placeholders)))
                .getSegments()
                .stream()
                .collect(Collectors.joining("/", "/", "")));
      }
    } catch (RuntimeException e) {
      LOGGER.warn(
          "Unable to normalize the url of the page {}",
          Optional.ofNullable(handler)
              .filter(IPageClassRequestHandler.class::isInstance)
              .map(IPageClassRequestHandler.class::cast)
              .map(IPageClassRequestHandler::getPageClass)
              .map(Class::getName)
              .or(() -> Optional.ofNullable(handler).map(Object::getClass).map(Class::getName))
              .orElse("unknown"),
          e);
      MDC.put(MDC_URL_NORMALIZE_KEY, "Unresolved url");
    }
  }

  /** Removes the value from the {@link MDC} at the end of the request. */
  @Override
  public void onDetach(RequestCycle cycle) {
    MDC.remove(MDC_URL_NORMALIZE_KEY);
  }
}
