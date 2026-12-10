package test.wicket.more.link.dto.page;

import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.mapper.parameter.PageParameters;

public class TestLinkDtoNotBookmarkablePage extends WebPage {

  private static final long serialVersionUID = 1L;

  public TestLinkDtoNotBookmarkablePage(PageParameters parameters, String value) {
    super(parameters);
  }
}
