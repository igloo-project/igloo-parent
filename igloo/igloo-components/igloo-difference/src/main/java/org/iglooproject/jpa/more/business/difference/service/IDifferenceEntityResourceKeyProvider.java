package org.iglooproject.jpa.more.business.difference.service;

/**
 * To be added to an {@link IDifferenceService} to declare the key part which identifies its entity
 * in the resource keys of the history (e.g. {@code user} for {@code business.user.*}). Ignored on
 * anything other than an {@link IDifferenceService}.
 */
public interface IDifferenceEntityResourceKeyProvider {

  /**
   * @return The resource key of the entity, also used for its subclasses having no key of their
   *     own. Never null.
   */
  String getEntityResourceKey();
}
