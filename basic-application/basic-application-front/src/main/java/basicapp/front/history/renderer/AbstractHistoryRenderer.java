package basicapp.front.history.renderer;

import basicapp.back.business.history.model.HistoryDifference;
import basicapp.back.business.history.model.HistoryLog;
import com.google.common.base.Joiner;
import igloo.wicket.renderer.Renderer;
import java.util.Optional;
import org.apache.wicket.injection.Injector;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.iglooproject.commons.util.fieldpath.FieldPath;
import org.iglooproject.commons.util.fieldpath.FieldPathComponent;
import org.iglooproject.jpa.more.business.history.service.IHistoryEntityResourceKeyService;

public abstract class AbstractHistoryRenderer<T> extends Renderer<T> {

  private static final long serialVersionUID = 1L;

  protected static final Joiner JOINER = Joiner.on("");

  protected static final String BUSINESS_ROOT = "business";

  protected static final String HISTORY_DIFFERENCE_ROOT = "history.difference";

  @SpringBean private IHistoryEntityResourceKeyService historyEntityResourceKeyService;

  protected String getEntityResourceKeyPart(HistoryDifference difference) {
    if (historyEntityResourceKeyService == null) {
      Injector.get().inject(this);
    }
    return Optional.ofNullable(difference.getRootLog())
        .map(HistoryLog::getMainObject)
        .map(historyEntityResourceKeyService::getEntityResourceKey)
        .orElse("");
  }

  protected static String getFieldPathKeyPart(FieldPath path) {
    return path.toString().replace(FieldPathComponent.ITEM.getName(), "");
  }
}
