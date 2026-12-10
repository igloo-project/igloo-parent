package org.iglooproject.wicket.more.security.authorization;

import java.util.Objects;
import java.util.function.Supplier;
import org.apache.wicket.Component;
import org.apache.wicket.Page;
import org.apache.wicket.authorization.Action;
import org.apache.wicket.authorization.IAuthorizationStrategy;
import org.apache.wicket.request.component.IRequestableComponent;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.request.resource.IResource;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorRegistry;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionBypassPage;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionEvaluator;
import org.iglooproject.wicket.more.link.dto.security.PageLinkPageInstantiation;

/**
 * Permissions are checked by the page factory, which has the page parameters: Wicket only gives the
 * page class here. This strategy refuses:
 *
 * <ul>
 *   <li>a page of the {@link PageLinkDescriptorRegistry} not built by the page factory;
 *   <li>a page without descriptor, unless it is a {@link IPageLinkPermissionBypassPage} or a Wicket
 *       page.
 * </ul>
 *
 * <p>Nothing is checked without {@link IPageLinkPermissionEvaluator}.
 */
public class PageLinkPermissionAuthorizationStrategy implements IAuthorizationStrategy {

  private final PageLinkDescriptorRegistry descriptorRegistry;

  private final Supplier<IPageLinkPermissionEvaluator> permissionEvaluatorSupplier;

  public PageLinkPermissionAuthorizationStrategy(
      PageLinkDescriptorRegistry descriptorRegistry,
      Supplier<IPageLinkPermissionEvaluator> permissionEvaluatorSupplier) {
    this.descriptorRegistry = Objects.requireNonNull(descriptorRegistry);
    this.permissionEvaluatorSupplier = Objects.requireNonNull(permissionEvaluatorSupplier);
  }

  @Override
  public <T extends IRequestableComponent> boolean isInstantiationAuthorized(
      Class<T> componentClass) {
    if (!Page.class.isAssignableFrom(componentClass)) {
      return true;
    }
    // App without DTO
    if (permissionEvaluatorSupplier.get() == null) {
      return true;
    }
    return descriptorRegistry
        .getDescriptor(componentClass.asSubclass(Page.class))
        .map(_ -> PageLinkPageInstantiation.isInstantiatedByPageFactory(componentClass))
        // Page without descriptor (Wicket page / Igloo Pages)
        .orElseGet(
            () ->
                IPageLinkPermissionBypassPage.class.isAssignableFrom(componentClass)
                    || componentClass.getName().startsWith("org.apache.wicket."));
  }

  @Override
  public boolean isActionAuthorized(Component component, Action action) {
    return true;
  }

  @Override
  public boolean isResourceAuthorized(IResource resource, PageParameters parameters) {
    return true;
  }
}
