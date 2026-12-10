package org.iglooproject.wicket.more.link.dto.security;

import java.util.Objects;
import java.util.function.Supplier;
import org.apache.wicket.MetaDataKey;
import org.apache.wicket.Page;
import org.apache.wicket.request.cycle.RequestCycle;

/**
 * Marks the page class being instantiated by the {@code PageLinkPageFactory}, after the link data
 * DTO extraction and permission check.
 *
 * <p>The {@code PageLinkPermissionAuthorizationStrategy} only gets the page class: it relies on
 * this mark to accept the instantiation of a page with a link descriptor, and to refuse it when the
 * page is built outside the page factory (e.g. {@code setResponsePage(new XxxPage(...))}).
 *
 * <p>A page with a link descriptor must therefore be reached through its descriptor (link, URL,
 * {@code restartResponseException()}), so that its DTO is always extracted from the page parameters
 * and its permission always checked.
 */
public final class PageLinkPageInstantiation {

  /** Request cycle metadata: page class currently instantiated by the page factory. */
  private static final MetaDataKey<Class<? extends Page>> INSTANTIATED_PAGE_CLASS =
      new MetaDataKey<>() {
        private static final long serialVersionUID = 1L;
      };

  private PageLinkPageInstantiation() {}

  /**
   * Runs the instantiation with the page class marked. The previous mark is restored afterwards,
   * even on exception, to support nested instantiations.
   */
  public static <T> T instantiate(Class<? extends Page> pageClass, Supplier<T> instantiation) {
    RequestCycle requestCycle = Objects.requireNonNull(RequestCycle.get());
    Class<? extends Page> previousPageClass = requestCycle.getMetaData(INSTANTIATED_PAGE_CLASS);
    requestCycle.setMetaData(INSTANTIATED_PAGE_CLASS, pageClass);
    try {
      return instantiation.get();
    } finally {
      requestCycle.setMetaData(INSTANTIATED_PAGE_CLASS, previousPageClass);
    }
  }

  /**
   * @return {@code true} if the page class is being instantiated by the page factory in the current
   *     request cycle.
   */
  public static boolean isInstantiatedByPageFactory(Class<?> pageClass) {
    RequestCycle requestCycle = RequestCycle.get();
    return requestCycle != null
        && pageClass.equals(requestCycle.getMetaData(INSTANTIATED_PAGE_CLASS));
  }
}
