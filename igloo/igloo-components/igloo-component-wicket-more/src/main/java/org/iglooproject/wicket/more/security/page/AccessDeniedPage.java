package org.iglooproject.wicket.more.security.page;

import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.iglooproject.wicket.more.AbstractCoreAuthenticatedSession;
import org.iglooproject.wicket.more.CoreDefaultExceptionMapper;
import org.iglooproject.wicket.more.application.CoreWicketAuthenticatedApplication;
import org.iglooproject.wicket.more.link.descriptor.generator.IBasicPageLinkGenerator;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionBypassPage;
import org.iglooproject.wicket.more.markup.html.CoreWebPage;

/**
 * This page is used when Spring Security catches an AccessDeniedException, either because Spring
 * Security detected an unauthorized access, or because Wicket did and the {@link
 * CoreDefaultExceptionMapper} threw an AccessDeniedException.
 *
 * <p>Due to how Spring Security is built, this generally can only happen for someone who already is
 * authenticated, but lacks the necessary authorizations.
 */
public class AccessDeniedPage extends CoreWebPage implements IPageLinkPermissionBypassPage {

  private static final long serialVersionUID = 4583415457223655426L;

  private final IBasicPageLinkGenerator redirectLinkGenerator;

  public AccessDeniedPage() {
    this(CoreWicketAuthenticatedApplication.get().getHomePageLinkGenerator());
  }

  protected AccessDeniedPage(IBasicPageLinkGenerator redirectLinkGenerator) {
    super(new PageParameters());
    this.redirectLinkGenerator = redirectLinkGenerator;
  }

  @Override
  protected void onInitialize() {
    super.onInitialize();

    AbstractCoreAuthenticatedSession.get().getFeedbackMessages().clear();
    AbstractCoreAuthenticatedSession.get().error(getString("access.denied"));

    throw redirectLinkGenerator.restartResponseException();
  }
}
