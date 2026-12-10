package test.wicket.more.link.dto.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.apache.wicket.ThreadContext;
import org.apache.wicket.util.tester.WicketTester;
import org.iglooproject.wicket.more.link.dto.security.PageLinkPageInstantiation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import test.wicket.more.link.dto.application.WicketMoreTestLinkDtoApplication;
import test.wicket.more.link.dto.page.TestLinkDtoFallbackPage;
import test.wicket.more.link.dto.page.TestLinkDtoPage;

class TestPageLinkPageInstantiation {

  private WicketTester tester;

  @BeforeEach
  void setUp() {
    tester = new WicketTester(new WicketMoreTestLinkDtoApplication());
  }

  @AfterEach
  void tearDown() {
    tester.destroy();
  }

  @Test
  void testInstantiate_Ok() {
    boolean result =
        PageLinkPageInstantiation.instantiate(
            TestLinkDtoPage.class,
            () -> PageLinkPageInstantiation.isInstantiatedByPageFactory(TestLinkDtoPage.class));

    assertThat(result).isTrue();
    assertThat(PageLinkPageInstantiation.isInstantiatedByPageFactory(TestLinkDtoPage.class))
        .isFalse();
  }

  @Test
  void testInstantiate_Nested() {
    boolean result =
        PageLinkPageInstantiation.instantiate(
            TestLinkDtoPage.class,
            () -> {
              PageLinkPageInstantiation.instantiate(TestLinkDtoFallbackPage.class, () -> null);
              return PageLinkPageInstantiation.isInstantiatedByPageFactory(TestLinkDtoPage.class);
            });

    assertThat(result).isTrue();
  }

  @Test
  void testInstantiate_IllegalStateException() {
    assertThatThrownBy(
            () ->
                PageLinkPageInstantiation.instantiate(
                    TestLinkDtoPage.class,
                    () -> {
                      throw new IllegalStateException();
                    }))
        .isInstanceOf(IllegalStateException.class);
    assertThat(PageLinkPageInstantiation.isInstantiatedByPageFactory(TestLinkDtoPage.class))
        .isFalse();
  }

  @Test
  void testIsInstantiatedByPageFactory_RequestCycleNull() {
    ThreadContext.setRequestCycle(null);

    boolean result = PageLinkPageInstantiation.isInstantiatedByPageFactory(TestLinkDtoPage.class);

    assertThat(result).isFalse();
  }

  @Test
  void testIsInstantiatedByPageFactory_OtherPageClass() {
    boolean result =
        PageLinkPageInstantiation.instantiate(
            TestLinkDtoPage.class,
            () ->
                PageLinkPageInstantiation.isInstantiatedByPageFactory(
                    TestLinkDtoFallbackPage.class));

    assertThat(result).isFalse();
  }
}
