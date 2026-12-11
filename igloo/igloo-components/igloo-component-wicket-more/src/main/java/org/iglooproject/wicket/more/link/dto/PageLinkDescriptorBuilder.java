package org.iglooproject.wicket.more.link.dto;

import java.util.Objects;
import java.util.function.Consumer;
import org.apache.wicket.Application;
import org.apache.wicket.Page;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.authorization.UnauthorizedInstantiationException;
import org.danekja.java.util.function.serializable.SerializableConsumer;
import org.iglooproject.functional.SerializableFunction2;
import org.iglooproject.functional.SerializableSupplier2;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkDescriptor;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkGenerator;
import org.iglooproject.wicket.more.link.dto.dto.ILinkDataDto;
import org.iglooproject.wicket.more.link.dto.mapping.LinkDataDtoMappingRegistry;

public class PageLinkDescriptorBuilder<P extends Page, D extends ILinkDataDto> {

  private final Class<P> pageClass;
  private final SerializableSupplier2<D> dataDtoFactory;
  private final LinkDataDtoMappingRegistry<D> mappingRegistry = new LinkDataDtoMappingRegistry<>();
  private SerializableConsumer<D> enforcer = _ -> {};
  private SerializableFunction2<D, String> permissionProvider = _ -> null;
  private SerializableSupplier2<? extends RuntimeException> invalidExceptionSupplier;
  private String invalidErrorMessageKey = "common.error.unexpected";
  private SerializableSupplier2<? extends RuntimeException> unauthorizedExceptionSupplier;
  private String unauthorizedErrorMessageKey = "common.error.unexpected";

  private PageLinkDescriptorBuilder(Class<P> pageClass, SerializableSupplier2<D> dataDtoFactory) {
    this.pageClass = pageClass;
    this.dataDtoFactory = dataDtoFactory;
    this.invalidExceptionSupplier =
        () -> new RestartResponseException(Application.get().getHomePage());
    this.unauthorizedExceptionSupplier = () -> new UnauthorizedInstantiationException(pageClass);
  }

  public static <P extends Page, D extends ILinkDataDto> PageLinkDescriptorBuilder<P, D> create(
      Class<P> pageClass, SerializableSupplier2<D> dtoFactory) {
    return new PageLinkDescriptorBuilder<>(pageClass, dtoFactory);
  }

  public PageLinkDescriptorBuilder<P, D> mapping(
      Consumer<LinkDataDtoMappingRegistry<D>> configurer) {
    configurer.accept(mappingRegistry);
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> enforce(SerializableConsumer<D> enforcer) {
    this.enforcer = Objects.requireNonNull(enforcer);
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> permission(
      SerializableFunction2<D, String> permissionProvider) {
    this.permissionProvider = Objects.requireNonNull(permissionProvider);
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> permission(String permission) {
    return permission(_ -> permission);
  }

  // Held by the descriptor, not the DTO: the redirection is a rule of the page, and a failed
  // extraction leaves no DTO to read it from. The fallback is a supplier because descriptors are
  // static fields that reference each other.
  // Default for invalid parameters: home page with the common.error.unexpected message. Each
  // overload only replaces the given part.
  public PageLinkDescriptorBuilder<P, D> onInvalid(
      SerializableSupplier2<? extends IPageLinkGenerator<?>> fallback) {
    Objects.requireNonNull(fallback);
    this.invalidExceptionSupplier = () -> fallback.get().restartResponseException();
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> onInvalid(String errorMessageKey) {
    this.invalidErrorMessageKey = Objects.requireNonNull(errorMessageKey);
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> onInvalid(
      SerializableSupplier2<? extends IPageLinkGenerator<?>> fallback, String errorMessageKey) {
    return onInvalid(fallback).onInvalid(errorMessageKey);
  }

  // Access denied by the permission evaluator: UnauthorizedInstantiationException (sign in or
  // access denied page) with the common.error.unexpected message by default, kept apart from the
  // invalid case so that a denied access is never reported as a broken link.
  public PageLinkDescriptorBuilder<P, D> onUnauthorized(
      SerializableSupplier2<? extends IPageLinkGenerator<?>> fallback) {
    Objects.requireNonNull(fallback);
    this.unauthorizedExceptionSupplier = () -> fallback.get().restartResponseException();
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> onUnauthorized(String errorMessageKey) {
    this.unauthorizedErrorMessageKey = Objects.requireNonNull(errorMessageKey);
    return this;
  }

  public PageLinkDescriptorBuilder<P, D> onUnauthorized(
      SerializableSupplier2<? extends IPageLinkGenerator<?>> fallback, String errorMessageKey) {
    return onUnauthorized(fallback).onUnauthorized(errorMessageKey);
  }

  public IPageLinkDescriptor<P, D> build() {
    return new PageLinkDescriptorImpl<>(
        pageClass,
        dataDtoFactory,
        mappingRegistry.build(),
        enforcer,
        permissionProvider,
        new PageLinkFailure(invalidExceptionSupplier, invalidErrorMessageKey),
        new PageLinkFailure(unauthorizedExceptionSupplier, unauthorizedErrorMessageKey));
  }
}
