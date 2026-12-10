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

// TODO RFO DTO -> Est-ce qu'on prévoit de pouvoir surcharger des choses ?
public class PageLinkPageFactory implements IPageFactory {

  private final IPageFactory defaultPageFactory = new DefaultPageFactory();

  private final PageLinkDescriptorRegistry descriptorRegistry;

  public PageLinkPageFactory(PageLinkDescriptorRegistry descriptorRegistry) {
    this.descriptorRegistry = Objects.requireNonNull(descriptorRegistry);
  }

  @Override
  public <C extends IRequestablePage> C newPage(Class<C> pageClass) {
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
    if (descriptor.isEmpty()) {
      return defaultPageFactory.newPage(pageClass, parameters);
    }
    PageParameters pageParameters = parameters == null ? new PageParameters() : parameters;
    ILinkDataDto dataDto = descriptor.get().extractOrRedirect(pageParameters);
    return PageLinkPageInstantiation.instantiate(
        pageClass.asSubclass(Page.class),
        () ->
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
                        ((Page) page).setWasCreatedBookmarkable(true);
                        return page;
                      } catch (InvocationTargetException e) {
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
                .orElseGet(() -> defaultPageFactory.newPage(pageClass, pageParameters)));
  }

  @Override
  public <C extends IRequestablePage> boolean isBookmarkable(Class<C> pageClass) {
    return (Page.class.isAssignableFrom(pageClass)
            && descriptorRegistry.getDescriptor(pageClass.asSubclass(Page.class)).isPresent())
        || defaultPageFactory.isBookmarkable(pageClass);
  }
}
