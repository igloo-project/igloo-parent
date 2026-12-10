package test.wicket.more.link.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.apache.wicket.RestartResponseException;
import org.apache.wicket.WicketRuntimeException;
import org.apache.wicket.markup.html.pages.PageExpiredErrorPage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringComponentInjector;
import org.apache.wicket.spring.test.ApplicationContextMock;
import org.apache.wicket.util.tester.WicketTester;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorBuilder;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorRegistry;
import org.iglooproject.wicket.more.link.dto.PageLinkPageFactory;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionEvaluator;
import org.iglooproject.wicket.more.security.authorization.PageLinkPermissionAuthorizationStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import test.wicket.more.link.dto.application.WicketMoreTestLinkDtoApplication;
import test.wicket.more.link.dto.dto.TestLinkDataDto;
import test.wicket.more.link.dto.page.TestLinkDtoDataPage;
import test.wicket.more.link.dto.page.TestLinkDtoErrorPage;
import test.wicket.more.link.dto.page.TestLinkDtoNotBookmarkablePage;
import test.wicket.more.link.dto.page.TestLinkDtoPage;
import test.wicket.more.link.dto.page.TestLinkDtoPermissionBypassPage;
import test.wicket.more.link.dto.page.TestLinkDtoRestartPage;

class TestPageLinkPageFactory {

  private WicketTester tester;

  @BeforeEach
  void setUp() {
    ApplicationContextMock applicationContext = new ApplicationContextMock();
    applicationContext.putBean(
        "pageLinkPermissionEvaluator",
        (IPageLinkPermissionEvaluator) (dataDto, permission) -> true);
    WicketMoreTestLinkDtoApplication application = new WicketMoreTestLinkDtoApplication();
    tester = new WicketTester(application);
    application
        .getComponentInstantiationListeners()
        .add(new SpringComponentInjector(application, applicationContext));
  }

  @AfterEach
  void tearDown() {
    tester.destroy();
  }

  @Test
  void testNewPage_Ok() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoDataPage.class, TestLinkDataDto::new).build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    TestLinkDtoDataPage result = pageFactory.newPage(TestLinkDtoDataPage.class);

    assertThat(result.getDataDto()).isNotNull();
  }

  @Test
  void testNewPage_DescriptorEmpty() {
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(new PageLinkDescriptorRegistry());

    TestLinkDtoPage result = pageFactory.newPage(TestLinkDtoPage.class);

    assertThat(result).isExactlyInstanceOf(TestLinkDtoPage.class);
  }

  @Test
  void testNewPageWithParameters_Ok() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoDataPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    TestLinkDtoDataPage result =
        pageFactory.newPage(TestLinkDtoDataPage.class, new PageParameters().add("id", 12L));

    assertThat(result.getDataDto().getId()).isEqualTo(12L);
    assertThat(result.getPageParameters().get("id").toLong()).isEqualTo(12L);
    assertThat(result.wasCreatedBookmarkable()).isTrue();
  }

  @Test
  void testNewPageWithParameters_DescriptorEmpty() {
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(new PageLinkDescriptorRegistry());

    TestLinkDtoPage result = pageFactory.newPage(TestLinkDtoPage.class, new PageParameters());

    assertThat(result).isExactlyInstanceOf(TestLinkDtoPage.class);
  }

  @Test
  void testNewPageWithParameters_ParametersNull() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoDataPage.class, TestLinkDataDto::new).build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    TestLinkDtoDataPage result = pageFactory.newPage(TestLinkDtoDataPage.class, null);

    assertThat(result.getDataDto()).isNotNull();
  }

  @Test
  void testNewPageWithParameters_ConstructorWithoutDto() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    TestLinkDtoPage result = pageFactory.newPage(TestLinkDtoPage.class, new PageParameters());

    assertThat(result).isExactlyInstanceOf(TestLinkDtoPage.class);
  }

  @Test
  void testNewPageWithParameters_RestartResponseException() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoRestartPage.class, TestLinkDataDto::new)
            .build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    assertThatThrownBy(
            () -> pageFactory.newPage(TestLinkDtoRestartPage.class, new PageParameters()))
        .isInstanceOf(RestartResponseException.class);
  }

  @Test
  void testNewPageWithParameters_WicketRuntimeException() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoErrorPage.class, TestLinkDataDto::new).build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    assertThatThrownBy(() -> pageFactory.newPage(TestLinkDtoErrorPage.class, new PageParameters()))
        .isInstanceOf(WicketRuntimeException.class)
        .hasRootCauseInstanceOf(IllegalStateException.class);
  }

  @Test
  void testNewPageWithParameters_PageLinkPermissionAuthorizationStrategy() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoDataPage.class, TestLinkDataDto::new).build());
    tester
        .getApplication()
        .getSecuritySettings()
        .setAuthorizationStrategy(
            new PageLinkPermissionAuthorizationStrategy(
                registry, () -> (dataDto, permission) -> true));
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    TestLinkDtoDataPage result =
        pageFactory.newPage(TestLinkDtoDataPage.class, new PageParameters());

    assertThat(result.getDataDto()).isNotNull();
  }

  @Test
  void testIsBookmarkable_Ok() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoDataPage.class, TestLinkDataDto::new).build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    boolean result = pageFactory.isBookmarkable(TestLinkDtoDataPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsBookmarkable_ConstructorWithoutDto() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new).build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    boolean result = pageFactory.isBookmarkable(TestLinkDtoPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsBookmarkable_ConstructorNotBookmarkable() {
    PageLinkDescriptorRegistry registry = new PageLinkDescriptorRegistry();
    registry.register(
        PageLinkDescriptorBuilder.create(TestLinkDtoNotBookmarkablePage.class, TestLinkDataDto::new)
            .build());
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(registry);

    boolean result = pageFactory.isBookmarkable(TestLinkDtoNotBookmarkablePage.class);

    assertThat(result).isFalse();
  }

  @Test
  void testIsBookmarkable_DescriptorEmpty() {
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(new PageLinkDescriptorRegistry());

    boolean result = pageFactory.isBookmarkable(TestLinkDtoDataPage.class);

    assertThat(result).isFalse();
  }

  @Test
  void testIsBookmarkable_PermissionBypassPage() {
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(new PageLinkDescriptorRegistry());

    boolean result = pageFactory.isBookmarkable(TestLinkDtoPermissionBypassPage.class);

    assertThat(result).isTrue();
  }

  @Test
  void testIsBookmarkable_WicketPage() {
    PageLinkPageFactory pageFactory = new PageLinkPageFactory(new PageLinkDescriptorRegistry());

    boolean result = pageFactory.isBookmarkable(PageExpiredErrorPage.class);

    assertThat(result).isTrue();
  }
}
