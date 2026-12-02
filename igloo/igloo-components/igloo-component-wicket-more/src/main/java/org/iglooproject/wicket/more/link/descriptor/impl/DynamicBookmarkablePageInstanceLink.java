package org.iglooproject.wicket.more.link.descriptor.impl;

public class DynamicBookmarkablePageInstanceLink extends DynamicBookmarkableLink {

  private static final long serialVersionUID = 1L;

  public DynamicBookmarkablePageInstanceLink(
      String wicketId, CorePageInstanceLinkGenerator pageInstanceLinkGenerator) {
    super(wicketId, pageInstanceLinkGenerator);
  }
}
