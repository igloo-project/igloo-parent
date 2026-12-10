package test.wicket.more.link.dto;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.iglooproject.functional.SerializableSupplier2;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorBuilder;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkGenerator;
import org.junit.jupiter.api.Test;
import test.wicket.more.link.dto.dto.TestLinkDataDto;
import test.wicket.more.link.dto.page.TestLinkDtoPage;

class TestPageLinkDescriptorBuilder {

  @Test
  void testOnInvalid_FallbackNull_NullPointerException() {
    PageLinkDescriptorBuilder<TestLinkDtoPage, TestLinkDataDto> builder =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new);

    assertThatNullPointerException()
        .isThrownBy(
            () -> builder.onInvalid((SerializableSupplier2<IPageLinkGenerator<?>>) null));
  }

  @Test
  void testOnInvalid_ErrorMessageKeyNull_NullPointerException() {
    PageLinkDescriptorBuilder<TestLinkDtoPage, TestLinkDataDto> builder =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new);

    assertThatNullPointerException().isThrownBy(() -> builder.onInvalid((String) null));
  }

  @Test
  void testOnUnauthorized_FallbackNull_NullPointerException() {
    PageLinkDescriptorBuilder<TestLinkDtoPage, TestLinkDataDto> builder =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new);

    assertThatNullPointerException()
        .isThrownBy(
            () -> builder.onUnauthorized((SerializableSupplier2<IPageLinkGenerator<?>>) null));
  }

  @Test
  void testOnUnauthorized_ErrorMessageKeyNull_NullPointerException() {
    PageLinkDescriptorBuilder<TestLinkDtoPage, TestLinkDataDto> builder =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new);

    assertThatNullPointerException().isThrownBy(() -> builder.onUnauthorized((String) null));
  }
}
