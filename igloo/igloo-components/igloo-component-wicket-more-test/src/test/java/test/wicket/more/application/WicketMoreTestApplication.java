package test.wicket.more.application;

import org.apache.wicket.Page;
import org.iglooproject.wicket.more.application.CoreWicketApplication;
import org.iglooproject.wicket.more.link.descriptor.builder.LinkDescriptorBuilder;
import org.iglooproject.wicket.more.link.descriptor.generator.IBasicPageLinkGenerator;

/** Stub. */
public class WicketMoreTestApplication extends CoreWicketApplication {

  @Override
  protected void mountApplicationPages() {
    // Nothing to do
  }

  @Override
  protected void mountApplicationResources() {
    // Nothing to do
  }

  @Override
  public Class<? extends Page> getHomePage() {
    return Page.class;
  }

  @Override
  public IBasicPageLinkGenerator getHomePageLinkGenerator() {
    return LinkDescriptorBuilder.start().page(getHomePage());
  }
}
