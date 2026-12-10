package org.iglooproject.wicket.more.link.dto.exception;

public class PageLinkUnauthorizedException extends PageLinkExtractionException {

  private static final long serialVersionUID = 1L;

  public PageLinkUnauthorizedException(String message) {
    super(message);
  }
}
