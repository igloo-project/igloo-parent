package org.iglooproject.jpa.more.business.history.service;

import org.iglooproject.jpa.more.business.difference.service.IDifferenceEntityResourceKeyProvider;
import org.iglooproject.jpa.more.business.history.model.embeddable.IHistoryValue;

public interface IHistoryEntityResourceKeyService {

  /**
   * @return The resource key declared by the {@link IDifferenceEntityResourceKeyProvider} of the
   *     entity class referenced by the value, or else of its closest superclass having one. Null if
   *     the value is null, does not reference an entity, or no {@link
   *     IDifferenceEntityResourceKeyProvider} is found.
   */
  String getEntityResourceKey(IHistoryValue value);
}
