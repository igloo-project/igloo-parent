package igloo.loginmdc.annotation;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.ClassUtils;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;

@Aspect
@Scope
@Order(HIGHEST_PRECEDENCE)
public class LogExecutionContributor implements SmartInitializingSingleton, BeanFactoryAware {

  private static final String LOG4J_EXECUTION_TIME_MAP_KEY = "execution-time";
  private static final String LOG4J_METHODE_SIGNATURE_MAP_KEY = "methode-signature";

  private BeanFactory beanFactory;

  @Override
  public void setBeanFactory(@NonNull BeanFactory beanFactory) {
    this.beanFactory = beanFactory;
  }

  /**
   * Fails the context startup when {@link LogExecution} is placed where it will never produce any
   * log. Checked once all singletons are created, so that the actual Spring proxies can be
   * inspected.
   */
  @Override
  public void afterSingletonsInstantiated() {
    if (!(beanFactory instanceof ConfigurableListableBeanFactory listableBeanFactory)) {
      return;
    }

    List<String> errors =
        Arrays.stream(listableBeanFactory.getSingletonNames())
            .flatMap(beanName -> checkBean(beanName, listableBeanFactory.getSingleton(beanName)))
            .distinct()
            .toList();

    if (!errors.isEmpty()) {
      throw new IllegalStateException(
          "@LogExecution placed where no log will ever be produced:\n - "
              + String.join("\n - ", errors));
    }
  }

  private Stream<String> checkBean(String beanName, Object bean) {
    if (bean == null) {
      return Stream.empty();
    }
    Class<?> targetClass = ClassUtils.getUserClass(AopUtils.getTargetClass(bean));
    // skips java.* and other classes that cannot carry @LogExecution
    if (!AnnotationUtils.isCandidateClass(targetClass, LogExecution.class)) {
      return Stream.empty();
    }

    return Stream.of(
            checkAnnotatedInterfaces(targetClass),
            checkAnnotatedInterfaceMethods(targetClass),
            checkAnnotatedClassNotProxied(beanName, bean, targetClass),
            // annotated methods of the class and of its parent classes
            Stream.<Class<?>>iterate(targetClass, Objects::nonNull, Class::getSuperclass)
                .flatMap(type -> Arrays.stream(type.getDeclaredMethods()))
                // bridge methods carry a copy of the annotations of the generic method they bridge
                .filter(
                    method -> method.isAnnotationPresent(LogExecution.class) && !method.isBridge())
                .flatMap(
                    method -> checkAnnotatedMethod(beanName, bean, targetClass, method).stream()))
        .flatMap(Function.identity());
  }

  /**
   * Annotation on an interface: the pointcut is evaluated on the implementation class and type
   * annotations are never inherited from interfaces.
   */
  private Stream<String> checkAnnotatedInterfaces(Class<?> targetClass) {
    return ClassUtils.getAllInterfacesForClassAsSet(targetClass).stream()
        .filter(beanInterface -> beanInterface.isAnnotationPresent(LogExecution.class))
        .map(beanInterface ->
            "%s: ignored on an interface, annotate the implementation class"
                .formatted(beanInterface.getSimpleName()));
  }

  /**
   * Annotation on an interface method: method annotations are not inherited, the implementing
   * method does not match the pointcut.
   */
  private Stream<String> checkAnnotatedInterfaceMethods(Class<?> targetClass) {
    return ClassUtils.getAllInterfacesForClassAsSet(targetClass).stream()
        .flatMap(beanInterface -> Arrays.stream(beanInterface.getDeclaredMethods()))
        .filter(interfaceMethod -> interfaceMethod.isAnnotationPresent(LogExecution.class))
        .map(interfaceMethod ->
            "%s: ignored on an interface method, annotate the implementing method"
                .formatted(toSignature(interfaceMethod)));
  }

  /**
   * Annotated class but bean not proxied (e.g. created before the auto-proxy creator, "not eligible
   * for auto-proxying"): no method is intercepted.
   */
  private Stream<String> checkAnnotatedClassNotProxied(
      String beanName, Object bean, Class<?> targetClass) {
    return Stream.of(targetClass)
        .filter(type -> !AopUtils.isAopProxy(bean) && type.isAnnotationPresent(LogExecution.class))
        .map(type -> "%s: bean '%s' is not proxied".formatted(type.getSimpleName(), beanName));
  }

  private Optional<String> checkAnnotatedMethod(
      String beanName, Object bean, Class<?> targetClass, Method method) {
    if (isOverriddenWithoutAnnotation(targetClass, method)) {
      return Optional.of(
          "%s: overridden in %s without @LogExecution"
              .formatted(toSignature(method), targetClass.getSimpleName()));
    }
    if (!AopUtils.isAopProxy(bean)) {
      // bean not proxied (e.g. created before the auto-proxy creator): the method is never
      // intercepted
      return Optional.of("%s: bean '%s' is not proxied".formatted(toSignature(method), beanName));
    }
    if (isNotDeclaredInJdkProxyInterfaces(bean, targetClass, method)) {
      return Optional.of(
          "%s: not declared in the interfaces of the JDK dynamic proxy"
              .formatted(toSignature(method)));
    }
    if (isNotInterceptedByCglibProxy(bean, method)) {
      return Optional.of(
          "%s: private, final or static method, not intercepted by the CGLIB proxy"
              .formatted(toSignature(method)));
    }
    return Optional.empty();
  }

  /**
   * Annotated in a parent class but overridden without {@link LogExecution}: the overriding method
   * is the one executed and it does not match the pointcut.
   */
  private boolean isOverriddenWithoutAnnotation(Class<?> targetClass, Method method) {
    return !ClassUtils.getMostSpecificMethod(method, targetClass)
        .isAnnotationPresent(LogExecution.class);
  }

  /**
   * JDK dynamic proxy: only the methods of the proxied interfaces can be called through the proxy,
   * any other method is only reachable by self-invocation (never intercepted). {@link
   * AopUtils#getMostSpecificMethod} resolves generic interface methods (save(T) -> save(User)).
   */
  private boolean isNotDeclaredInJdkProxyInterfaces(
      Object bean, Class<?> targetClass, Method method) {
    return AopUtils.isJdkDynamicProxy(bean)
        && Arrays.stream(((Advised) bean).getProxiedInterfaces())
            .flatMap(proxiedInterface -> Arrays.stream(proxiedInterface.getMethods()))
            .noneMatch(interfaceMethod ->
                AopUtils.getMostSpecificMethod(interfaceMethod, targetClass).equals(method));
  }

  /**
   * CGLIB proxy: private, final and static methods cannot be overridden by the proxy subclass, they
   * are executed without the advice.
   */
  private static boolean isNotInterceptedByCglibProxy(Object bean, Method method) {
    return AopUtils.isCglibProxy(bean)
        && (Modifier.isPrivate(method.getModifiers())
            || Modifier.isFinal(method.getModifiers())
            || Modifier.isStatic(method.getModifiers()));
  }

  private static String toSignature(Method method) {
    return "%s#%s(%s)"
        .formatted(
            method.getDeclaringClass().getSimpleName(),
            method.getName(),
            Arrays.stream(method.getParameterTypes())
                .map(Class::getSimpleName)
                .collect(Collectors.joining(", ")));
  }

  @Around(
      "@annotation(igloo.loginmdc.annotation.LogExecution) "
          + "|| @within(igloo.loginmdc.annotation.LogExecution) ")
  public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
    Class<?> clazz = joinPoint.getTarget().getClass();
    Logger logger = LoggerFactory.getLogger(clazz);

    if (!logger.isInfoEnabled()) {
      return joinPoint.proceed();
    }

    LogExecution annotation = getAnnotation(joinPoint);
    if (annotation == null) {
      return joinPoint.proceed();
    }

    String methodName = joinPoint.getSignature().getName();
    String argsTypes = getMethodArgsTypes(joinPoint);
    String methodeSignature = "%s#%s(%s)".formatted(clazz.getSimpleName(), methodName, argsTypes);

    StopWatch stopWatch = new StopWatch(clazz.getSimpleName() + "#" + methodName);

    // BEFORE
    try {
      MDC.put(LOG4J_METHODE_SIGNATURE_MAP_KEY, methodeSignature);
      StringBuilder beforeBuilder = new StringBuilder();
      beforeBuilder.append(
          StringUtils.hasText(annotation.beforeLogMessage())
              ? parseExpression(joinPoint, annotation.beforeLogMessage())
              : "Entering method: " + methodeSignature);

      if (StringUtils.hasText(annotation.LogMessageAdditionalInformation())) {
        beforeBuilder
            .append(" - ")
            .append(parseExpression(joinPoint, annotation.LogMessageAdditionalInformation()));
      }

      logger
          .atLevel(annotation.beforeLogLevel().resolve(annotation.level()))
          .log(beforeBuilder.toString());
    } catch (Exception e) {
      logger.error("LogExecution : before log parsing error", e);
    } finally {
      MDC.remove(LOG4J_METHODE_SIGNATURE_MAP_KEY);
    }

    try {
      // EXECUTION
      stopWatch.start();
      Object result = joinPoint.proceed();
      stopWatch.stop();

      // AFTER RETURNING
      try {
        MDC.put(LOG4J_METHODE_SIGNATURE_MAP_KEY, methodeSignature);
        MDC.put(LOG4J_EXECUTION_TIME_MAP_KEY, "%ss".formatted(stopWatch.getTotalTimeSeconds()));

        StringBuilder successBuilder = new StringBuilder();
        successBuilder.append(
            StringUtils.hasText(annotation.afterReturningLogMessage())
                ? parseExpression(joinPoint, annotation.afterReturningLogMessage())
                : "Exiting method: " + methodeSignature);

        if (StringUtils.hasText(annotation.LogMessageAdditionalInformation())) {
          successBuilder
              .append(" - ")
              .append(parseExpression(joinPoint, annotation.LogMessageAdditionalInformation()));
        }

        logger
            .atLevel(annotation.afterReturningLogLevel().resolve(annotation.level()))
            .log(successBuilder.toString());
      } catch (Exception e) {
        logger.error("LogExecution : after returning log parsing error", e);
      } finally {
        MDC.remove(LOG4J_METHODE_SIGNATURE_MAP_KEY);
        MDC.remove(LOG4J_EXECUTION_TIME_MAP_KEY);
      }

      return result;

      // catch errors and exceptions
    } catch (Throwable ex) {
      // AFTER THROWING
      try {
        if (stopWatch.isRunning()) {
          stopWatch.stop();
        }
        MDC.put(LOG4J_METHODE_SIGNATURE_MAP_KEY, methodeSignature);
        MDC.put(LOG4J_EXECUTION_TIME_MAP_KEY, "%ss".formatted(stopWatch.getTotalTimeSeconds()));

        StringBuilder errorBuilder = new StringBuilder();
        errorBuilder.append(
            StringUtils.hasText(annotation.afterThrowingLogMessage())
                ? parseExpression(joinPoint, annotation.afterThrowingLogMessage())
                : "Exiting method %s#%s(%s) with exception = %s : %s"
                    .formatted(
                        clazz.getSimpleName(),
                        methodName,
                        argsTypes,
                        ex.getClass().getSimpleName(),
                        ex.getMessage()));

        if (StringUtils.hasText(annotation.LogMessageAdditionalInformation())) {
          errorBuilder
              .append(" - ")
              .append(parseExpression(joinPoint, annotation.LogMessageAdditionalInformation()));
        }

        logger
            .atLevel(annotation.afterThrowingLogLevel().resolve(annotation.level()))
            .setCause(annotation.afterThrowingLogStackTrace() ? ex : null)
            .log(errorBuilder.toString());
      } catch (Exception e) {
        logger.error("LogExecution : after throwing log parsing error", e);
      } finally {
        MDC.remove(LOG4J_METHODE_SIGNATURE_MAP_KEY);
        MDC.remove(LOG4J_EXECUTION_TIME_MAP_KEY);
      }

      throw ex; // re-throw original exception
    }
  }

  private LogExecution getAnnotation(JoinPoint joinPoint) {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Class<?> targetClass = joinPoint.getTarget().getClass();
    Method method = ClassUtils.getMostSpecificMethod(signature.getMethod(), targetClass);

    return Optional.ofNullable(
            AnnotatedElementUtils.findMergedAnnotation(method, LogExecution.class))
        .orElseGet(
            () -> AnnotatedElementUtils.findMergedAnnotation(targetClass, LogExecution.class));
  }

  private String getMethodArgsTypes(JoinPoint joinPoint) {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Class<?>[] parameterTypes = signature.getParameterTypes();

    if (parameterTypes == null || parameterTypes.length == 0) {
      return "";
    }

    return Arrays.stream(parameterTypes)
        .map(Class::getSimpleName)
        .collect(Collectors.joining(", "));
  }

  private String parseExpression(JoinPoint joinPoint, String logMessage) {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    String[] parameterNames = signature.getParameterNames();
    Object[] args = joinPoint.getArgs();

    StandardEvaluationContext context = new StandardEvaluationContext();
    for (int i = 0; i < parameterNames.length; i++) {
      context.setVariable(parameterNames[i], args[i]);
    }

    return new SpelExpressionParser()
        .parseExpression(logMessage, new TemplateParserContext())
        .getValue(context, String.class);
  }
}
