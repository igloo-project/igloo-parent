package org.iglooproject.wicket.more.security.page;

import org.apache.wicket.Session;
import org.iglooproject.wicket.more.application.CoreWicketAuthenticatedApplication;
import org.iglooproject.wicket.more.link.descriptor.generator.IBasicPageLinkGenerator;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionBypassPage;
import org.iglooproject.wicket.more.markup.html.CoreWebPage;

public class LoginFailurePage extends CoreWebPage implements IPageLinkPermissionBypassPage {

  private static final long serialVersionUID = 7256074713578695000L;

  public LoginFailurePage() {
    this(CoreWicketAuthenticatedApplication.get().getSignInPageLinkGenerator());
  }

  protected LoginFailurePage(IBasicPageLinkGenerator signInPageLinkGenerator) {
    Session.get().error(getLocalizer().getString("login.failed", this));

    throw signInPageLinkGenerator.restartResponseException();
  }
}
