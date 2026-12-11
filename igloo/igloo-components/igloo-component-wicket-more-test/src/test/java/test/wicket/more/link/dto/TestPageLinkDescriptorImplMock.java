package test.wicket.more.link.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicLong;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.authorization.UnauthorizedInstantiationException;
import org.apache.wicket.core.request.handler.RenderPageRequestHandler;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.request.IRequestHandlerDelegate;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringComponentInjector;
import org.apache.wicket.spring.test.ApplicationContextMock;
import org.apache.wicket.util.tester.WicketTester;
import org.iglooproject.wicket.more.link.dto.PageLinkDescriptorBuilder;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkDescriptor;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkGenerator;
import org.iglooproject.wicket.more.link.dto.dto.AccessibleLinkDataDto;
import org.iglooproject.wicket.more.link.dto.exception.PageLinkUnauthorizedException;
import org.iglooproject.wicket.more.link.dto.security.IPageLinkPermissionEvaluator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import test.wicket.more.link.dto.application.WicketMoreTestLinkDtoApplication;
import test.wicket.more.link.dto.dto.TestLinkDataDto;
import test.wicket.more.link.dto.page.TestLinkDtoFallbackPage;
import test.wicket.more.link.dto.page.TestLinkDtoPage;

@ExtendWith(MockitoExtension.class)
class TestPageLinkDescriptorImplMock {

  @Mock private IPageLinkPermissionEvaluator permissionEvaluatorMock;

  private WicketTester tester;

  @BeforeEach
  void setUp() {
    ApplicationContextMock applicationContext = new ApplicationContextMock();
    applicationContext.putBean("pageLinkPermissionEvaluator", permissionEvaluatorMock);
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
  void testIsValid_AccessibleLinkDataDto() {
    IPageLinkDescriptor<TestLinkDtoPage, AccessibleLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, AccessibleLinkDataDto::new)
            .permission("READ")
            .build();

    boolean result = descriptor.generator().isValid();

    verify(permissionEvaluatorMock, never()).hasPermission(any(), any());
    assertThat(result).isTrue();
  }

  @Test
  void testIsValid_Customizer() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(true);

    boolean result = descriptor.generator(d -> d.setId(2L)).isValid();

    verify(permissionEvaluatorMock)
        .hasPermission(argThat(d -> ((TestLinkDataDto) d).getId().equals(2L)), eq("READ"));
    assertThat(result).isTrue();
  }

  @Test
  void testDetach_Customizer() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(true);
    AtomicLong id = new AtomicLong(2L);
    IPageLinkGenerator<TestLinkDtoPage> generator = descriptor.generator(d -> d.setId(id.get()));
    generator.isValid();
    id.set(3L);

    generator.isValid();
    generator.detach();
    generator.isValid();

    verify(permissionEvaluatorMock, times(2))
        .hasPermission(argThat(d -> ((TestLinkDataDto) d).getId().equals(2L)), eq("READ"));
    verify(permissionEvaluatorMock)
        .hasPermission(argThat(d -> ((TestLinkDataDto) d).getId().equals(3L)), eq("READ"));
  }

  @Test
  void testIsValid_Enforce() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .enforce(d -> d.setId(1L))
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(true);

    boolean result = descriptor.generator().isValid();

    verify(permissionEvaluatorMock)
        .hasPermission(argThat(d -> ((TestLinkDataDto) d).getId().equals(1L)), eq("READ"));
    assertThat(result).isTrue();
  }

  @Test
  void testRestartResponseException_Enforce() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .enforce(d -> d.setId(1L))
            .build();

    RestartResponseException result =
        descriptor.generator(d -> d.setId(2L)).restartResponseException();

    assertThat(
            ((RenderPageRequestHandler)
                    ((IRequestHandlerDelegate) result.getReplacementRequestHandler())
                        .getDelegateHandler())
                .getPageParameters()
                .get("id")
                .toLongObject())
        .isEqualTo(1L);
  }

  @Test
  void testGet_Unauthorized_PageLinkUnauthorizedException() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(false);

    assertThatThrownBy(() -> descriptor.extractor().get(new PageParameters()))
        .isInstanceOf(PageLinkUnauthorizedException.class);
  }

  @Test
  void testGet_AccessibleLinkDataDto() throws Exception {
    IPageLinkDescriptor<TestLinkDtoPage, AccessibleLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, AccessibleLinkDataDto::new)
            .permission("READ")
            .build();

    AccessibleLinkDataDto result = descriptor.extractor().get(new PageParameters());

    verify(permissionEvaluatorMock, never()).hasPermission(any(), any());
    assertThat(result).isNotNull();
  }

  @Test
  void testExtractOrRedirect_Ok() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(true);

    TestLinkDataDto result = descriptor.extractOrRedirect(new PageParameters().add("id", 12L));

    verify(permissionEvaluatorMock).hasPermission(result, "READ");
    assertThat(result.getId()).isEqualTo(12L);
  }

  @Test
  void testExtractOrRedirect_Enforce() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .enforce(d -> d.setId(1L))
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(true);

    TestLinkDataDto result = descriptor.extractOrRedirect(new PageParameters().add("id", 12L));

    verify(permissionEvaluatorMock).hasPermission(result, "READ");
    assertThat(result.getId()).isEqualTo(1L);
  }

  @Test
  void testExtractOrRedirect_Unauthorized_UnauthorizedInstantiationException() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(false);

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOf(UnauthorizedInstantiationException.class);
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Unexpected error");
  }

  @Test
  void testExtractOrRedirect_UnauthorizedFallback_RestartResponseException() {
    IPageLinkDescriptor<TestLinkDtoFallbackPage, AccessibleLinkDataDto> fallbackDescriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoFallbackPage.class, AccessibleLinkDataDto::new)
            .build();
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .onUnauthorized(fallbackDescriptor::generator)
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(false);

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOfSatisfying(
            RestartResponseException.class,
            e ->
                assertThat(
                        ((RenderPageRequestHandler)
                                ((IRequestHandlerDelegate) e.getReplacementRequestHandler())
                                    .getDelegateHandler())
                            .getPageClass())
                    .isEqualTo(TestLinkDtoFallbackPage.class));
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Unexpected error");
  }

  @Test
  void testExtractOrRedirect_UnauthorizedErrorMessageKey_UnauthorizedInstantiationException() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .onUnauthorized("test.linkDto.unauthorized")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(false);

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOf(UnauthorizedInstantiationException.class);
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Unauthorized link");
  }

  @Test
  void testExtractOrRedirect_UnauthorizedFallbackErrorMessageKey_RestartResponseException() {
    IPageLinkDescriptor<TestLinkDtoFallbackPage, AccessibleLinkDataDto> fallbackDescriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoFallbackPage.class, AccessibleLinkDataDto::new)
            .build();
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .permission("READ")
            .onUnauthorized(fallbackDescriptor::generator, "test.linkDto.unauthorized")
            .build();
    when(permissionEvaluatorMock.hasPermission(any(TestLinkDataDto.class), eq("READ")))
        .thenReturn(false);

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOfSatisfying(
            RestartResponseException.class,
            e ->
                assertThat(
                        ((RenderPageRequestHandler)
                                ((IRequestHandlerDelegate) e.getReplacementRequestHandler())
                                    .getDelegateHandler())
                            .getPageClass())
                    .isEqualTo(TestLinkDtoFallbackPage.class));
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Unauthorized link");
  }

  @Test
  void testExtractOrRedirect_Invalid_RestartResponseException() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .permission("READ")
            .build();

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOfSatisfying(
            RestartResponseException.class,
            e ->
                assertThat(
                        ((RenderPageRequestHandler)
                                ((IRequestHandlerDelegate) e.getReplacementRequestHandler())
                                    .getDelegateHandler())
                            .getPageClass())
                    .isEqualTo(tester.getApplication().getHomePage()));
    verify(permissionEvaluatorMock, never()).hasPermission(any(), any());
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Unexpected error");
  }

  @Test
  void testExtractOrRedirect_InvalidFallback_RestartResponseException() {
    IPageLinkDescriptor<TestLinkDtoFallbackPage, AccessibleLinkDataDto> fallbackDescriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoFallbackPage.class, AccessibleLinkDataDto::new)
            .build();
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .permission("READ")
            .onInvalid(fallbackDescriptor::generator)
            .build();

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOfSatisfying(
            RestartResponseException.class,
            e ->
                assertThat(
                        ((RenderPageRequestHandler)
                                ((IRequestHandlerDelegate) e.getReplacementRequestHandler())
                                    .getDelegateHandler())
                            .getPageClass())
                    .isEqualTo(TestLinkDtoFallbackPage.class));
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Unexpected error");
  }

  @Test
  void testExtractOrRedirect_InvalidErrorMessageKey_RestartResponseException() {
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .permission("READ")
            .onInvalid("test.linkDto.invalid")
            .build();

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOfSatisfying(
            RestartResponseException.class,
            e ->
                assertThat(
                        ((RenderPageRequestHandler)
                                ((IRequestHandlerDelegate) e.getReplacementRequestHandler())
                                    .getDelegateHandler())
                            .getPageClass())
                    .isEqualTo(tester.getApplication().getHomePage()));
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Invalid link");
  }

  @Test
  void testExtractOrRedirect_InvalidFallbackErrorMessageKey_RestartResponseException() {
    IPageLinkDescriptor<TestLinkDtoFallbackPage, AccessibleLinkDataDto> fallbackDescriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoFallbackPage.class, AccessibleLinkDataDto::new)
            .build();
    IPageLinkDescriptor<TestLinkDtoPage, TestLinkDataDto> descriptor =
        PageLinkDescriptorBuilder.create(TestLinkDtoPage.class, TestLinkDataDto::new)
            .mapping(
                m ->
                    m.map(
                        a ->
                            a.name("id")
                                .mapLong(TestLinkDataDto::getId, TestLinkDataDto::setId)
                                .required()))
            .permission("READ")
            .onInvalid(fallbackDescriptor::generator, "test.linkDto.invalid")
            .build();

    assertThatThrownBy(() -> descriptor.extractOrRedirect(new PageParameters()))
        .isInstanceOfSatisfying(
            RestartResponseException.class,
            e ->
                assertThat(
                        ((RenderPageRequestHandler)
                                ((IRequestHandlerDelegate) e.getReplacementRequestHandler())
                                    .getDelegateHandler())
                            .getPageClass())
                    .isEqualTo(TestLinkDtoFallbackPage.class));
    assertThat(tester.getSession().getFeedbackMessages().messages(null))
        .extracting(FeedbackMessage::getMessage)
        .containsExactly("Invalid link");
  }
}
