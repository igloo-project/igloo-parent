package org.iglooproject.wicket.more.link.dto;

import java.io.Serializable;
import java.util.Objects;
import java.util.function.Supplier;
import org.apache.wicket.Application;
import org.apache.wicket.Session;
import org.iglooproject.functional.SerializableSupplier2;
import org.iglooproject.wicket.more.link.dto.base.IPageLinkGenerator;

record PageLinkFailure(
    SerializableSupplier2<? extends IPageLinkGenerator<?>> fallback, String errorMessageKey)
    implements Serializable {

  PageLinkFailure {
    Objects.requireNonNull(errorMessageKey);
  }

  RuntimeException exception(Supplier<? extends RuntimeException> defaultException) {
    Session.get()
        .error(
            Application.get()
                .getResourceSettings()
                .getLocalizer()
                .getString(errorMessageKey, null));
    return fallback != null ? fallback.get().restartResponseException() : defaultException.get();
  }
}
