package test.wicket.more.form;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.wicket.feedback.DefaultCleanupFeedbackMessageFilter;
import org.apache.wicket.protocol.http.mock.MockHttpServletRequest;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.util.tester.WicketTester;

class FormErrorTester extends WicketTester {

  private static final Pattern TAG = Pattern.compile("<\\w[^>]*\\sid=\"(\\w+)\"[^>]*>");

  private static final Pattern CSS_CLASS = Pattern.compile("\\sclass=\"([^\"]*)\"");

  private static final Pattern TOGGLE =
      Pattern.compile(
          "getElementById\\('(\\w+)'\\)\\?\\.classList\\.toggle\\('is-invalid', (true|false)\\)");

  private static final Pattern PRIORITY_EVALUATE =
      Pattern.compile("<priority-evaluate>.*?</priority-evaluate>", Pattern.DOTALL);

  private static final Pattern VUE =
      Pattern.compile("vueInit\\.(append|remove)InputCssClass\\([\"'](\\w+)[\"'], [\"']is-invalid");

  private final Set<String> invalidMarkupIds = new HashSet<>();

  FormErrorTester(FormErrorPattern pattern) {
    super(new FormErrorTestApplication(pattern));
    // WicketTester keeps every feedback message, a real application drops the rendered ones
    getApplication()
        .getApplicationSettings()
        .setFeedbackMessageCleanupFilter(new DefaultCleanupFeedbackMessageFilter());
    startPage(FormErrorTestPage.class);
  }

  @Override
  public boolean processRequest(
      MockHttpServletRequest request, IRequestHandler requestHandler, boolean redirect) {
    boolean processed = super.processRequest(request, requestHandler, redirect);
    String response = getLastResponseAsString();
    if (!response.contains("<ajax-response>")) {
      invalidMarkupIds.clear();
    }
    // Like wicket-ajax: these scripts run before the components are replaced, the others after
    PRIORITY_EVALUATE.matcher(response).results().map(MatchResult::group).forEach(this::toggle);
    Matcher tag = TAG.matcher(response);
    while (tag.find()) {
      Matcher cssClass = CSS_CLASS.matcher(tag.group());
      updateInvalid(
          tag.group(1),
          cssClass.find() && List.of(cssClass.group(1).split(" ")).contains("is-invalid"));
    }
    toggle(PRIORITY_EVALUATE.matcher(response).replaceAll(""));
    Matcher vue = VUE.matcher(response);
    while (vue.find()) {
      updateInvalid(vue.group(2), "append".equals(vue.group(1)));
    }
    return processed;
  }

  private void toggle(String script) {
    TOGGLE
        .matcher(script)
        .results()
        .forEach(toggle -> updateInvalid(toggle.group(1), Boolean.parseBoolean(toggle.group(2))));
  }

  private void updateInvalid(String markupId, boolean invalid) {
    if (invalid) {
      invalidMarkupIds.add(markupId);
    } else {
      invalidMarkupIds.remove(markupId);
    }
  }

  void executeAjaxEventWithResponseLost(String path, String event) {
    Set<String> previousInvalidMarkupIds = Set.copyOf(invalidMarkupIds);
    executeAjaxEvent(path, event);
    invalidMarkupIds.clear();
    invalidMarkupIds.addAll(previousInvalidMarkupIds);
  }

  List<String> getInvalidPaths() {
    List<String> paths = new ArrayList<>();
    getLastRenderedPage()
        .visitChildren((component, _) -> {
          if (component.getOutputMarkupId() && invalidMarkupIds.contains(component.getMarkupId())) {
            paths.add(component.getPageRelativePath());
          }
        });
    return paths;
  }

  boolean isRefreshed(String path) {
    return getLastResponseAsString()
        .contains(
            "<component id=\"%s\""
                .formatted(getComponentFromLastRenderedPage(path, false).getMarkupId()));
  }
}
