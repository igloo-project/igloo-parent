package igloo.jqueryui;

import org.apache.wicket.request.resource.CssResourceReference;

public final class JQueryUiCssResourceReference extends CssResourceReference {

  private static final long serialVersionUID = 1L;

  private static final JQueryUiCssResourceReference INSTANCE = new JQueryUiCssResourceReference();

  private JQueryUiCssResourceReference() {
    super(JQueryUiCssResourceReference.class, "jquery-ui.css");
  }

  public static JQueryUiCssResourceReference get() {
    return INSTANCE;
  }
}
