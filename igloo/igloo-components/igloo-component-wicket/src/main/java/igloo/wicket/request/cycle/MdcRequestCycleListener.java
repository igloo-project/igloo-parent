package igloo.wicket.request.cycle;

import igloo.wicket.request.mapper.MdcMountedMapper;
import org.apache.wicket.core.request.handler.IPageClassRequestHandler;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.cycle.IRequestCycleListener;
import org.apache.wicket.request.cycle.RequestCycle;
import org.slf4j.MDC;

/** Fallback and cleanup of the {@link MdcMountedMapper#MDC_URL_NORMALIZE_KEY} {@link MDC} value. */
public class MdcRequestCycleListener implements IRequestCycleListener {

  /** Puts the page class simple name in the {@link MDC} if no mount path has been set. */
  @Override
  public void onRequestHandlerResolved(RequestCycle cycle, IRequestHandler handler) {
    if (MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY) == null
        && handler instanceof IPageClassRequestHandler pageClassRequestHandler) {
      MDC.put(
          MdcMountedMapper.MDC_URL_NORMALIZE_KEY,
          pageClassRequestHandler.getPageClass().getSimpleName());
    }
  }

  /** Removes the value from the {@link MDC} at the end of the request. */
  @Override
  public void onDetach(RequestCycle cycle) {
    MDC.remove(MdcMountedMapper.MDC_URL_NORMALIZE_KEY);
  }
}
