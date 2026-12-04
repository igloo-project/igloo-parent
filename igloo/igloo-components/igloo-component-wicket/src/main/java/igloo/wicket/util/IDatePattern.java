package igloo.wicket.util;

import java.io.Serializable;

public interface IDatePattern extends Serializable {

  String getJavaPatternKey();

  String getJavascriptPatternKey();

  boolean capitalize();
}
