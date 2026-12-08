package test.request.cycle;

import static org.assertj.core.api.Assertions.assertThat;

import igloo.wicket.request.cycle.MdcRequestCycleListener;
import igloo.wicket.request.mapper.MdcMountedMapper;
import org.apache.wicket.core.request.handler.BookmarkablePageRequestHandler;
import org.apache.wicket.core.request.handler.PageProvider;
import org.apache.wicket.mock.MockHomePage;
import org.apache.wicket.request.http.handler.RedirectRequestHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class TestMdcRequestCycleListener {

  @AfterEach
  void tearDown() {
    MDC.remove(MdcMountedMapper.MDC_URL_NORMALIZE_KEY);
  }

  @Test
  void testOnRequestHandlerResolved_Ok() {
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(
        null, new BookmarkablePageRequestHandler(new PageProvider(MockHomePage.class)));

    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isEqualTo("MockHomePage");
  }

  @Test
  void testOnRequestHandlerResolved_MdcNotNull() {
    MDC.put(MdcMountedMapper.MDC_URL_NORMALIZE_KEY, "/test/{id}");
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(
        null, new BookmarkablePageRequestHandler(new PageProvider(MockHomePage.class)));

    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isEqualTo("/test/{id}");
  }

  @Test
  void testOnRequestHandlerResolved_HandlerNotPageClass() {
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(null, new RedirectRequestHandler("/test"));

    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isNull();
  }

  @Test
  void testOnDetach_Ok() {
    MDC.put(MdcMountedMapper.MDC_URL_NORMALIZE_KEY, "/test/{id}");
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onDetach(null);

    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isNull();
  }
}
