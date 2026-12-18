package org.iglooproject.jpa.more.business.history.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceEntityResourceKeyProvider;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceService;
import org.iglooproject.jpa.more.business.history.model.embeddable.IHistoryValue;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.ResolvableType;

public class HistoryEntityResourceKeyServiceImpl implements IHistoryEntityResourceKeyService {

  private final Map<Class<?>, IDifferenceEntityResourceKeyProvider>
      entityResourceKeyProvidersByEntityClass = new HashMap<>();

  public HistoryEntityResourceKeyServiceImpl(List<IDifferenceService<?>> differenceServices) {
    differenceServices.stream()
        .filter(IDifferenceEntityResourceKeyProvider.class::isInstance)
        .map(IDifferenceEntityResourceKeyProvider.class::cast)
        .forEach(entityResourceKeyProvider -> {
          Class<?> differenceServiceClass = AopUtils.getTargetClass(entityResourceKeyProvider);
          ResolvableType differenceServiceType =
              ResolvableType.forClass(IDifferenceService.class, differenceServiceClass);
          Class<?> entityClass = differenceServiceType.resolveGeneric(0);
          if (entityClass == null || differenceServiceType.hasUnresolvableGenerics()) {
            throw new IllegalStateException(
                String.format(
                    "Unable to resolve the entity type of %s", differenceServiceClass.getName()));
          }
          if (entityResourceKeyProvider.getEntityResourceKey() == null) {
            throw new IllegalStateException(
                String.format(
                    "%s must provide an entity resource key", differenceServiceClass.getName()));
          }
          entityResourceKeyProvidersByEntityClass.putIfAbsent(
              entityClass, entityResourceKeyProvider);
        });
  }

  @Override
  public String getEntityResourceKey(IHistoryValue value) {
    return Optional.ofNullable(value)
        .map(IHistoryValue::getReference)
        .flatMap(reference ->
            // The reference holds the concrete entity class, whereas the difference service
            // may be declared on one of its superclasses: the most specific one wins.
            Stream.<Class<?>>iterate(reference.getType(), Objects::nonNull, Class::getSuperclass)
                .map(entityResourceKeyProvidersByEntityClass::get)
                .filter(Objects::nonNull)
                .findFirst())
        .map(IDifferenceEntityResourceKeyProvider::getEntityResourceKey)
        .orElse(null);
  }
}
