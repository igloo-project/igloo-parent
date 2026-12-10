package test.wicket.more.link.dto.page;

import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import test.wicket.more.link.dto.dto.TestLinkDataDto;

public class TestLinkDtoErrorPage extends WebPage {

  private static final long serialVersionUID = 1L;

  public TestLinkDtoErrorPage(PageParameters parameters, TestLinkDataDto dataDto) {
    super(parameters);
    throw new IllegalStateException();
  }
}
