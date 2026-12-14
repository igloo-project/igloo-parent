package test.request.cycle;

import static org.assertj.core.api.Assertions.assertThat;

import igloo.wicket.request.cycle.MdcRequestCycleListener;
import org.apache.wicket.core.request.handler.BookmarkablePageRequestHandler;
import org.apache.wicket.core.request.handler.PageProvider;
import org.apache.wicket.core.request.mapper.MountedMapper;
import org.apache.wicket.mock.MockHomePage;
import org.apache.wicket.mock.MockWebRequest;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.Url;
import org.apache.wicket.request.http.handler.RedirectRequestHandler;
import org.apache.wicket.util.tester.DummyHomePage;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class TestMdcRequestCycleListener {

  @AfterEach
  void tearDown() {
    MDC.remove(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY);
  }

  @Test
  void testOnRequestHandlerResolved_Ok() {
    WicketTester tester = new WicketTester();
    MountedMapper mapper =
        tester.getApplication().mountPage("/test/${id}/detail/", DummyHomePage.class);
    IRequestHandler handler = mapper.mapRequest(new MockWebRequest(Url.parse("test/12/detail/")));
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(tester.getRequestCycle(), handler);
    tester.destroy();

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY))
        .isEqualTo("/test/{id}/detail/");
  }

  @Test
  void testOnRequestHandlerResolved_NoTrailingSlash() {
    WicketTester tester = new WicketTester();
    MountedMapper mapper = tester.getApplication().mountPage("/test/${id}", DummyHomePage.class);
    IRequestHandler handler = mapper.mapRequest(new MockWebRequest(Url.parse("test/12")));
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(tester.getRequestCycle(), handler);
    tester.destroy();

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY)).isEqualTo("/test/{id}");
  }

  @Test
  void testOnRequestHandlerResolved_MdcNotNull() {
    MDC.put(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY, "/test/{id}");
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(
        null, new BookmarkablePageRequestHandler(new PageProvider(MockHomePage.class)));

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY)).isEqualTo("/test/{id}");
  }

  @Test
  void testOnRequestHandlerResolved_HandlerNotPageClass() {
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(null, new RedirectRequestHandler("/test"));

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY)).isNull();
  }

  @Test
  void testOnRequestHandlerResolved_PageMountedTwice() {
    WicketTester tester = new WicketTester();
    MountedMapper mapper = tester.getApplication().mountPage("/first", DummyHomePage.class);
    tester.getApplication().mountPage("/second", DummyHomePage.class);
    IRequestHandler handler = mapper.mapRequest(new MockWebRequest(Url.parse("first")));
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(tester.getRequestCycle(), handler);
    tester.destroy();

    // one value per page: the last mounted path is used, whatever the requested one
    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY)).isEqualTo("/second");
  }

  @Test
  void testOnRequestHandlerResolved_PageNotMounted() {
    WicketTester tester = new WicketTester();
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onRequestHandlerResolved(
        tester.getRequestCycle(),
        new BookmarkablePageRequestHandler(new PageProvider(DummyHomePage.class)));
    tester.destroy();

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY))
        .isEqualTo("/wicket/bookmarkable/" + DummyHomePage.class.getName());
  }

  @Test
  void testOnRequestHandlerResolved_HomePage() {
    WicketTester tester = new WicketTester();
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    // MockHomePage is the home page of the WicketTester application
    listener.onRequestHandlerResolved(
        tester.getRequestCycle(),
        new BookmarkablePageRequestHandler(new PageProvider(MockHomePage.class)));
    tester.destroy();

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY)).isEqualTo("/");
  }

  @Test
  void testOnDetach_Ok() {
    MDC.put(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY, "/test/{id}");
    MdcRequestCycleListener listener = new MdcRequestCycleListener();

    listener.onDetach(null);

    assertThat(MDC.get(MdcRequestCycleListener.MDC_URL_NORMALIZE_KEY)).isNull();
  }
}
