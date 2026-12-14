package org.iglooproject.jpa.more.business.history.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Translation key segment of an entity, used to display its history differences (e.g.
 * {@code @HistoryResourceKey("dossier.commerce")} on {@code DossierCommerce}).
 *
 * <p>By convention, non-annotated entities use their simple class name in lowerCamelCase.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface HistoryResourceKey {

  /** Key segment, without leading dot (e.g. {@code dossier.commerce}). */
  String value();
}
