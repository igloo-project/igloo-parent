package test.wicket.more.link.dto.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.apache.wicket.authorization.UnauthorizedInstantiationException;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.pages.PageExpiredErrorPage;
import org.apache.wicket.util.tester.WicketTester;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorBuilder;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorRegistry;
import org.iglooproject.wicket.more.link.dto.security.PageLinkPageInstantiation;
import org.iglooproject.wicket.more.security.authorization.PageLinkPermissionAuthorizationStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import test.wicket.more.link.dto.application.WicketMoreTestLinkDtoApplication;
import test.wicket.more.link.dto.dto.TestLinkDataDto;
import test.wicket.more.link.dto.page.TestLinkDtoPage;
import test.wicket.more.link.dto.page.TestLinkDtoPermissionBypassPage;

class TestPageLinkPermissionAuthorizationStrategy {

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
  void testIsInstantiationAuthorized_Ok() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(registry, () -> (dataDto, permission) -> true);

    boolean result =
        PageLinkPageInstantiation.instantiate(
            TestLinkDtoPage.class, () -> strategy.isInstantiationAuthorized(TestLinkDtoPage.class));

    assertThat(result).isTrue();
  }

  @Test
  void testIsInstantiationAuthorized_ComponentNotPage() {
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(
            new PageLinkDescriptorRegistry(), () -> (dataDto, permission) -> true);

    boolean result = strategy.isInstantiationAuthorized(Label.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsInstantiationAuthorized_PermissionEvaluatorNull() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(registry, () -> null);

    boolean result = strategy.isInstantiationAuthorized(TestLinkDtoPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsInstantiationAuthorized_PermissionEvaluatorNull_PageNotRegistered() {
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(new PageLinkDescriptorRegistry(), () -> null);

    boolean result = strategy.isInstantiationAuthorized(TestLinkDtoPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsInstantiationAuthorized_DescriptorNotInstantiatedByPageFactory() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(registry, () -> (dataDto, permission) -> true);

    boolean result = strategy.isInstantiationAuthorized(TestLinkDtoPage.class);

    assertThat(result).isFalse();
  }

  @Test
  void testIsInstantiationAuthorized_PermissionBypassPage() {
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(
            new PageLinkDescriptorRegistry(), () -> (dataDto, permission) -> true);

    boolean result = strategy.isInstantiationAuthorized(TestLinkDtoPermissionBypassPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsInstantiationAuthorized_WicketPage() {
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(
            new PageLinkDescriptorRegistry(), () -> (dataDto, permission) -> true);

    boolean result = strategy.isInstantiationAuthorized(PageExpiredErrorPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsInstantiationAuthorized_PageNotRegistered() {
    PageLinkPermissionAuthorizationStrategy strategy =
        new PageLinkPermissionAuthorizationStrategy(
            new PageLinkDescriptorRegistry(), () -> (dataDto, permission) -> true);

    boolean result = strategy.isInstantiationAuthorized(TestLinkDtoPage.class);

    assertThat(result).isFalse();
  }

  @Test
  void testIsInstantiationAuthorized_NewPageByPageFactory() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    tester
        .getApplication()
        .getSecuritySettings()
        .setAuthorizationStrategy(
            new PageLinkPermissionAuthorizationStrategy(
                registry, () -> (dataDto, permission) -> true));

    TestLinkDtoPage result =
        PageLinkPageInstantiation.instantiate(TestLinkDtoPage.class, TestLinkDtoPage::new);

    assertThat(result).isNotNull();
  }

  @Test
  void
      testIsInstantiationAuthorized_NewPageOutsidePageFactory_UnauthorizedInstantiationException() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    tester
        .getApplication()
        .getSecuritySettings()
        .setAuthorizationStrategy(
            new PageLinkPermissionAuthorizationStrategy(
                registry, () -> (dataDto, permission) -> true));

    assertThatThrownBy(TestLinkDtoPage::new).isInstanceOf(UnauthorizedInstantiationException.class);
  }
}
