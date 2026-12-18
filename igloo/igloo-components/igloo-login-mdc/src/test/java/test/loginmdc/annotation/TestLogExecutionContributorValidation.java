package test.loginmdc.annotation;

import static org.assertj.core.api.Assertions.assertThat;

import igloo.loginmdc.annotation.LogExecution;
import igloo.loginmdc.annotation.LogExecutionContributor;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.AopInfrastructureBean;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import test.loginmdc.model.DummyUser;

class TestLogExecutionContributorValidation {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner().withUserConfiguration(AopConfiguration.class);

  @Test
  void testAfterSingletonsInstantiated_JdkProxyMethodInInterface() {
    contextRunner
        .withBean(IJdkProxyService.class, JdkProxyServiceImpl::new)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  void testAfterSingletonsInstantiated_JdkProxyGenericInterface() {
    contextRunner
        .withBean(IGenericService.class, GenericServiceImpl::new)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  void testAfterSingletonsInstantiated_JdkProxyInterfaceFromParentClass() {
    contextRunner
        .withBean(IParentService.class, ChildServiceImpl::new)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  void testAfterSingletonsInstantiated_CglibProxy() {
    contextRunner
        .withBean(NoInterfaceService.class, NoInterfaceService::new)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  void testAfterSingletonsInstantiated_AnnotationOnClass() {
    contextRunner
        .withBean(IAnnotatedClassService.class, AnnotatedClassServiceImpl::new)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  void testAfterSingletonsInstantiated_JdkProxyMethodNotInInterface_IllegalStateException() {
    contextRunner
        .withBean(IMethodNotInInterfaceService.class, MethodNotInInterfaceServiceImpl::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("MethodNotInInterfaceServiceImpl#methodNotInInterface()"));
  }

  @Test
  void testAfterSingletonsInstantiated_CglibProxyFinalMethod_IllegalStateException() {
    contextRunner
        .withBean(FinalMethodService.class, FinalMethodService::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("FinalMethodService#finalMethod()"));
  }

  @Test
  void testAfterSingletonsInstantiated_CglibProxyPrivateMethod_IllegalStateException() {
    contextRunner
        .withBean(PrivateMethodService.class, PrivateMethodService::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("PrivateMethodService#privateMethod()"));
  }

  @Test
  void testAfterSingletonsInstantiated_CglibProxyStaticMethod_IllegalStateException() {
    contextRunner
        .withBean(StaticMethodService.class, StaticMethodService::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("StaticMethodService#staticMethod()"));
  }

  @Test
  void testAfterSingletonsInstantiated_AnnotationOnInterface_IllegalStateException() {
    contextRunner
        .withBean(IAnnotatedInterfaceService.class, AnnotatedInterfaceServiceImpl::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("IAnnotatedInterfaceService"));
  }

  @Test
  void testAfterSingletonsInstantiated_AnnotationOnInterfaceMethod_IllegalStateException() {
    contextRunner
        .withBean(IAnnotatedInterfaceMethodService.class, AnnotatedInterfaceMethodServiceImpl::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("IAnnotatedInterfaceMethodService#method()"));
  }

  @Test
  void testAfterSingletonsInstantiated_NotProxied_IllegalStateException() {
    contextRunner
        .withBean(INotProxiedService.class, NotProxiedServiceImpl::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("NotProxiedServiceImpl#method()"));
  }

  @Test
  void testAfterSingletonsInstantiated_OverriddenWithoutAnnotation_IllegalStateException() {
    contextRunner
        .withBean(OverridingChildService.class, OverridingChildService::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("AnnotatedParentService#method()"));
  }

  @Test
  void testAfterSingletonsInstantiated_SeveralErrors_IllegalStateException() {
    contextRunner
        .withBean(IMethodNotInInterfaceService.class, MethodNotInInterfaceServiceImpl::new)
        .withBean(FinalMethodService.class, FinalMethodService::new)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("MethodNotInInterfaceServiceImpl#methodNotInInterface()")
                    .hasMessageContaining("FinalMethodService#finalMethod()"));
  }

  @Configuration
  @EnableAspectJAutoProxy
  static class AopConfiguration {

    @Bean
    public LogExecutionContributor logExecutionContributor() {
      return new LogExecutionContributor();
    }
  }

  interface IJdkProxyService {

    void method();
  }

  static class JdkProxyServiceImpl implements IJdkProxyService {

    @LogExecution
    @Override
    public void method() {
      // Nothing to do
    }
  }

  interface IGenericService<T> {

    void save(T value);
  }

  static class GenericServiceImpl implements IGenericService<DummyUser> {

    @LogExecution
    @Override
    public void save(DummyUser value) {
      // Nothing to do
    }
  }

  interface IParentService {

    void method();
  }

  abstract static class AbstractParentService implements IParentService {}

  static class ChildServiceImpl extends AbstractParentService {

    @LogExecution
    @Override
    public void method() {
      // Nothing to do
    }
  }

  static class NoInterfaceService {

    @LogExecution
    public void method() {
      // Nothing to do
    }
  }

  interface IAnnotatedClassService {

    void method();
  }

  @LogExecution
  static class AnnotatedClassServiceImpl implements IAnnotatedClassService {

    @Override
    public void method() {
      // Nothing to do
    }
  }

  interface IMethodNotInInterfaceService {

    void method();
  }

  static class MethodNotInInterfaceServiceImpl implements IMethodNotInInterfaceService {

    @LogExecution
    @Override
    public void method() {
      // Nothing to do
    }

    @LogExecution
    public void methodNotInInterface() {
      // Nothing to do
    }
  }

  static class FinalMethodService {

    @LogExecution
    public final void finalMethod() {
      // Nothing to do
    }
  }

  static class PrivateMethodService {

    @LogExecution
    public void method() {
      privateMethod();
    }

    @LogExecution
    private void privateMethod() {
      // Nothing to do
    }
  }

  static class StaticMethodService {

    @LogExecution
    public void method() {
      staticMethod();
    }

    @LogExecution
    public static void staticMethod() {
      // Nothing to do
    }
  }

  @LogExecution
  interface IAnnotatedInterfaceService {

    void method();
  }

  static class AnnotatedInterfaceServiceImpl implements IAnnotatedInterfaceService {

    @Override
    public void method() {
      // Nothing to do
    }
  }

  interface IAnnotatedInterfaceMethodService {

    @LogExecution
    void method();
  }

  static class AnnotatedInterfaceMethodServiceImpl implements IAnnotatedInterfaceMethodService {

    @Override
    public void method() {
      // Nothing to do
    }
  }

  interface INotProxiedService {

    void method();
  }

  // the auto-proxy creator never proxies an AopInfrastructureBean: simulates a bean created
  // before the auto-proxy creator ("not eligible for auto-proxying")
  static class NotProxiedServiceImpl implements INotProxiedService, AopInfrastructureBean {

    @LogExecution
    @Override
    public void method() {
      // Nothing to do
    }
  }

  static class AnnotatedParentService {

    @LogExecution
    public void method() {
      // Nothing to do
    }
  }

  static class OverridingChildService extends AnnotatedParentService {

    @Override
    public void method() {
      // Nothing to do
    }
  }
}
