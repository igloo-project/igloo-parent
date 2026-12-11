package org.iglooproject.wicket.more.link.dto.base;

import java.io.Serializable;
import org.apache.wicket.Page;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.danekja.java.util.function.serializable.SerializableConsumer;
import org.iglooproject.wicket.more.link.dto.dto.ILinkDataDto;

public interface IPageLinkDescriptor<P extends Page, D extends ILinkDataDto> extends Serializable {

  Class<P> getPageClass();

  /**
   * @return a new, empty, data DTO from the descriptor factory.
   */
  D newDataDto();

  IPageLinkGenerator<P> generator();

  IPageLinkGenerator<P> generator(SerializableConsumer<D> customizer);

  IPageLinkExtractor<D> extractor();

  D extractOrRedirect(PageParameters parameters);
}
