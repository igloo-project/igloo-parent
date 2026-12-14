package org.iglooproject.wicket.more.link.dto;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import org.apache.wicket.IPageFactory;
import org.apache.wicket.Page;
import org.apache.wicket.WicketRuntimeException;
import org.apache.wicket.authorization.AuthorizationException;
import org.apache.wicket.markup.MarkupException;
import org.apache.wicket.request.RequestHandlerExecutor.ReplaceHandlerException;
import org.apache.wicket.request.component.IRequestablePage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.session.DefaultPageFactory;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkDescriptor;
import org.iglooproject.wicket.more.link.dto.dto.ILinkDataDto;
import org.iglooproject.wicket.more.link.dto.security.PageLinkPageInstantiation;

/**
 * Page factory for the pages registered with a link descriptor in the {@link
 * PageLinkDescriptorRegistry}.
 *
 * <p>The link data DTO is extracted from the page parameters, and its permission checked, before
 * the page is built: a page never receives an invalid or unauthorized DTO. On failure, the
 * descriptor redirects ({@code onInvalid} / {@code onUnauthorized}) and the page is not built.
 *
 * <p>The page is then built with its {@code (PageParameters, D)} constructor, inside {@link
 * PageLinkPageInstantiation} so that the authorization strategy accepts it.
 *
 * <p>Other pages and components are delegated to the Wicket {@link DefaultPageFactory}.
 */
public class PageLinkPageFactory implements IPageFactory {

  private final IPageFactory defaultPageFactory = new DefaultPageFactory();

  private final PageLinkDescriptorRegistry descriptorRegistry;

  public PageLinkPageFactory(PageLinkDescriptorRegistry descriptorRegistry) {
    this.descriptorRegistry = Objects.requireNonNull(descriptorRegistry);
  }

  @Override
  public <C extends IRequestablePage> C newPage(Class<C> pageClass) {
    // Extract and check DTO for registred pages (build without parameters)
    if (!Page.class.isAssignableFrom(pageClass)
        || descriptorRegistry.getDescriptor(pageClass.asSubclass(Page.class)).isEmpty()) {
      return defaultPageFactory.newPage(pageClass);
    }
    return newPage(pageClass, new PageParameters());
  }

  @Override
  public <C extends IRequestablePage> C newPage(Class<C> pageClass, PageParameters parameters) {
    if (!Page.class.isAssignableFrom(pageClass)) {
      return defaultPageFactory.newPage(pageClass, parameters);
    }
    Optional<IPageLinkDescriptor<?, ?>> descriptor =
        descriptorRegistry.getDescriptor(pageClass.asSubclass(Page.class));
    // Page without link descriptor (igloo / wicket / ...)
    if (descriptor.isEmpty()) {
      return defaultPageFactory.newPage(pageClass, parameters);
    }
    PageParameters pageParameters = parameters == null ? new PageParameters() : parameters;
    // Invalid or unauthorized DTO: throws the descriptor failure (onInvalid / onUnauthorized)
    ILinkDataDto dataDto = descriptor.get().extractOrRedirect(pageParameters);
    // Marks the page as built by this factory, for PageLinkPermissionAuthorizationStrategy
    return PageLinkPageInstantiation.instantiate(
        pageClass.asSubclass(Page.class),
        () ->
            // has constructor (PageParameters, Dto)
            Arrays.stream(pageClass.getDeclaredConstructors())
                .filter(
                    constructor ->
                        constructor.getParameterCount() == 2
                            && PageParameters.class.equals(constructor.getParameterTypes()[0])
                            && constructor.getParameterTypes()[1].isInstance(dataDto))
                .findFirst()
                .map(
                    constructor -> {
                      try {
                        C page = pageClass.cast(constructor.newInstance(pageParameters, dataDto));
                        // Same as DefaultPageFactory for any page it builds
                        ((Page) page).setWasCreatedBookmarkable(true);
                        return page;
                      } catch (InvocationTargetException e) {
                        // Same as DefaultPageFactory: redirects, authorization and markup errors
                        // thrown by the page constructor are rethrown as is, for Wicket to handle
                        if (e.getTargetException() instanceof ReplaceHandlerException
                            || e.getTargetException() instanceof AuthorizationException
                            || e.getTargetException() instanceof MarkupException) {
                          throw (RuntimeException) e.getTargetException();
                        }
                        throw new WicketRuntimeException(
                            "Can't instantiate page using constructor '" + constructor + "'.", e);
                      } catch (ReflectiveOperationException e) {
                        throw new WicketRuntimeException(
                            "Can't instantiate page using constructor '" + constructor + "'.", e);
                      }
                    })
                // No DTO constructor: the page is built as usual, its DTO having been checked
                .orElseGet(() -> defaultPageFactory.newPage(pageClass, pageParameters)));
  }

  // A registered page with a (PageParameters, D) constructor can be rebuilt from its URL by this
  // factory (DTO extracted from the page parameters), even if DefaultPageFactory cannot. Other
  // pages, including pages without link descriptor, are checked by DefaultPageFactory
  @Override
  public <C extends IRequestablePage> boolean isBookmarkable(Class<C> pageClass) {
    return (Page.class.isAssignableFrom(pageClass)
            && descriptorRegistry.getDescriptor(pageClass.asSubclass(Page.class)).isPresent()
            && Arrays.stream(pageClass.getDeclaredConstructors())
                .anyMatch(
                    constructor ->
                        constructor.getParameterCount() == 2
                            && PageParameters.class.equals(constructor.getParameterTypes()[0])
                            && ILinkDataDto.class.isAssignableFrom(
                                constructor.getParameterTypes()[1])))
        || defaultPageFactory.isBookmarkable(pageClass);
  }
}
