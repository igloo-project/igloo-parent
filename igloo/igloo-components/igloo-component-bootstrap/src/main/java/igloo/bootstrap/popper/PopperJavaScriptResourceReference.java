package igloo.bootstrap.popper;

import de.agilecoders.wicket.webjars.request.resource.WebjarsJavaScriptResourceReference;

public final class PopperJavaScriptResourceReference extends WebjarsJavaScriptResourceReference {

  private static final long serialVersionUID = 1L;

  private static final PopperJavaScriptResourceReference INSTANCE =
      new PopperJavaScriptResourceReference();

  private PopperJavaScriptResourceReference() {
    super("popperjs__core/current/dist/umd/popper.js");
  }

  public static PopperJavaScriptResourceReference get() {
    return INSTANCE;
  }
}
