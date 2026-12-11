package org.iglooproject.wicket.more.security.page;

import org.apache.wicket.authroles.authentication.AuthenticatedWebSession;
import org.iglooproject.wicket.more.application.CoreWicketAuthenticatedApplication;
import org.iglooproject.wicket.more.link.descriptor.generator.IBasicPageLinkGenerator;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionBypassPage;
import org.iglooproject.wicket.more.markup.html.CoreWebPage;

public class LogoutPage extends CoreWebPage implements IPageLinkPermissionBypassPage {

  private static final long serialVersionUID = -1336719504268894384L;

  public LogoutPage() {
    this(CoreWicketAuthenticatedApplication.get().getSignInPageLinkGenerator());
  }

  protected LogoutPage(IBasicPageLinkGenerator signInPageLinkGenerator) {
    if (AuthenticatedWebSession.exists()) {
      AuthenticatedWebSession.get().invalidate();
    }

    throw signInPageLinkGenerator.restartResponseException();
  }
}
