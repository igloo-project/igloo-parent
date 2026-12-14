package basicapp.front.history.renderer;

import basicapp.back.business.history.model.HistoryDifference;
import basicapp.back.business.history.model.HistoryLog;
import com.google.common.base.Joiner;
import igloo.wicket.renderer.Renderer;
import org.iglooproject.commons.util.fieldpath.FieldPath;
import org.iglooproject.commons.util.fieldpath.FieldPathComponent;
import org.iglooproject.jpa.business.generic.model.GenericEntityReference;
import org.iglooproject.jpa.more.business.history.annotation.HistoryResourceKey;
import org.iglooproject.jpa.more.business.history.model.embeddable.HistoryValue;

public abstract class AbstractHistoryRenderer<T> extends Renderer<T> {

  private static final long serialVersionUID = 1L;

  protected static final Joiner JOINER = Joiner.on("");

  protected static final String BUSINESS_ROOT = "business";

  protected static final String HISTORY_DIFFERENCE_ROOT = "history.difference";

  protected static String getEntityResourceKeyPart(HistoryDifference difference) {
    HistoryLog log = difference.getRootLog();
    if (log != null) {
      String part = getEntityResourceKeyPart(log.getMainObject());
      if (part != null) {
        return part;
      }
    }
    return "";
  }

  private static String getEntityResourceKeyPart(HistoryValue object) {
    GenericEntityReference<?, ?> reference = object.getReference();
    if (reference != null) {
      HistoryResourceKey resourceKey = reference.getType().getAnnotation(HistoryResourceKey.class);
      if (resourceKey != null) {
        return "." + resourceKey.value();
      }
      String simpleName = reference.getType().getSimpleName();
      return "." + Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }
    return null;
  }

  protected static String getFieldPathKeyPart(FieldPath path) {
    return path.toString().replace(FieldPathComponent.ITEM.getName(), "");
  }
}
