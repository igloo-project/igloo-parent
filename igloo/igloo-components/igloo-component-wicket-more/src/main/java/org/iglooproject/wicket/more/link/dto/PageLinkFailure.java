package org.iglooproject.wicket.more.link.dto;

import java.io.Serializable;
import java.util.Objects;
import org.apache.wicket.Application;
import org.apache.wicket.Session;
import org.iglooproject.functional.SerializableSupplier2;

record PageLinkFailure(
    SerializableSupplier2<? extends RuntimeException> exceptionSupplier, String errorMessageKey)
    implements Serializable {

  PageLinkFailure {
    Objects.requireNonNull(exceptionSupplier);
    Objects.requireNonNull(errorMessageKey);
  }

  RuntimeException exception() {
    Session.get()
        .error(
            Application.get()
                .getResourceSettings()
                .getLocalizer()
                .getString(errorMessageKey, null));
    return exceptionSupplier.get();
  }
}
