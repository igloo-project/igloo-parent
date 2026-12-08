package test.request.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import igloo.wicket.request.mapper.MdcMountedMapper;
import org.apache.wicket.mock.MockHomePage;
import org.apache.wicket.mock.MockWebRequest;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.Url;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class TestMdcMountedMapper {

  @AfterEach
  void tearDown() {
    MDC.remove(MdcMountedMapper.MDC_URL_NORMALIZE_KEY);
  }

  @Test
  void testMapRequest_Ok() {
    WicketTester tester = new WicketTester();
    MdcMountedMapper mapper = new MdcMountedMapper("/test/${id}/detail", MockHomePage.class);

    IRequestHandler result = mapper.mapRequest(new MockWebRequest(Url.parse("test/12/detail")));
    tester.destroy();

    assertThat(result).isNotNull();
    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isEqualTo("/test/{id}/detail");
  }

  @Test
  void testMapRequest_HandlerNull() {
    WicketTester tester = new WicketTester();
    MdcMountedMapper mapper = new MdcMountedMapper("/test/${id}/detail", MockHomePage.class);

    IRequestHandler result = mapper.mapRequest(new MockWebRequest(Url.parse("other/12")));
    tester.destroy();

    assertThat(result).isNull();
    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isNull();
  }

  @Test
  void testMapRequest_OptionalPlaceholder() {
    WicketTester tester = new WicketTester();
    MdcMountedMapper mapper = new MdcMountedMapper("/test/#{id}", MockHomePage.class);

    IRequestHandler result = mapper.mapRequest(new MockWebRequest(Url.parse("test")));
    tester.destroy();

    assertThat(result).isNotNull();
    assertThat(MDC.get(MdcMountedMapper.MDC_URL_NORMALIZE_KEY)).isEqualTo("/test/{id}");
  }
}
