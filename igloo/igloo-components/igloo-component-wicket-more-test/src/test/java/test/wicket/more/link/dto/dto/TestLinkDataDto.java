package test.wicket.more.link.dto.dto;

import org.iglooproject.wicket.more.link.dto.dto.ILinkDataDto;

public class TestLinkDataDto implements ILinkDataDto {

  private static final long serialVersionUID = 1L;

  private Long id;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }
}
