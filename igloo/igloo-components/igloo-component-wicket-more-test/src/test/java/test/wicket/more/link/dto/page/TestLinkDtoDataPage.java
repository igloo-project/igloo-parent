package test.wicket.more.link.dto.page;

import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import test.wicket.more.link.dto.dto.TestLinkDataDto;

public class TestLinkDtoDataPage extends WebPage {

  private static final long serialVersionUID = 1L;

  private final TestLinkDataDto dataDto;

  public TestLinkDtoDataPage(PageParameters parameters, TestLinkDataDto dataDto) {
    super(parameters);
    this.dataDto = dataDto;
  }

  public TestLinkDataDto getDataDto() {
    return dataDto;
  }
}
