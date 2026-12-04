package org.iglooproject.wicket.more.markup.html.template.js.clipboard;

import de.agilecoders.wicket.webjars.request.resource.WebjarsJavaScriptResourceReference;

public final class ClipboardJavaScriptResourceReference extends WebjarsJavaScriptResourceReference {

  private static final long serialVersionUID = 1L;

  private static final ClipboardJavaScriptResourceReference INSTANCE =
      new ClipboardJavaScriptResourceReference();

  private ClipboardJavaScriptResourceReference() {
    super("clipboard/current/dist/clipboard.js");
  }

  public static ClipboardJavaScriptResourceReference get() {
    return INSTANCE;
  }
}
