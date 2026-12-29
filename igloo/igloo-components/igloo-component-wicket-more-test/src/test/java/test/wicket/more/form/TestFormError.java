package test.wicket.more.form;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.apache.wicket.Page;
import org.apache.wicket.WicketRuntimeException;
import org.apache.wicket.serialize.java.JavaSerializer;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TestFormError {

  private FormErrorTester tester;

  @AfterEach
  void tearDown() {
    tester.destroy();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_Ok(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    FormTester formTester = tester.newFormTester("root:nested");
    formTester.setValue("text", "ok");

    tester.executeAjaxEvent("root:nested:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldTypes(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("fields:ajaxSubmit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder(
            "fields:text",
            "fields:textArea",
            "fields:password",
            "fields:select",
            "fields:select2",
            "fields:select2Multiple",
            "fields:checkBox",
            "fields:radioGroup:a",
            "fields:radioGroup:b",
            "fields:checkGroup:a",
            "fields:checkGroup:b",
            "fields:panel",
            "fields:date");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_DatePickerTagInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    String markupId = tester.getComponentFromLastRenderedPage("fields:date").getMarkupId();

    tester.executeAjaxEvent("fields:ajaxSubmit", "click");
    String result = tester.getLastResponseAsString();

    assertThat(result)
        .contains(
            "document.getElementById('%s')?.classList.toggle('is-invalid', true);"
                .formatted(markupId));
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FormRefreshed(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("root:nested:submit", "click");
    boolean result = tester.isRefreshed("root:nested");

    assertThat(result).isEqualTo(FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern));
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("fields:ajaxSubmit", "click");
    FormTester formTester = tester.newFormTester("fields");
    formTester.setValue("text", "ok");
    formTester.setValue("select2", "0");
    formTester.setValue("date", "28/12/2026");

    tester.executeAjaxEvent("fields:ajaxSubmit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder(
            "fields:textArea",
            "fields:password",
            "fields:select",
            "fields:select2Multiple",
            "fields:checkBox",
            "fields:radioGroup:a",
            "fields:radioGroup:b",
            "fields:checkGroup:a",
            "fields:checkGroup:b",
            "fields:panel");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldInvalidWithPreviousResponseLost(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEventWithResponseLost("state:submit", "click");

    tester.executeAjaxEvent("state:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldCorrectedWithPreviousResponseLost(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("text", "ok");
    formTester.setValue("updated", "abc");
    formTester.setValue("disabled", "ok");
    tester.executeAjaxEventWithResponseLost("state:submit", "click");

    tester.executeAjaxEvent("state:submit", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_FIELD_BEHAVIOR.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_WithoutProcessing(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("fields:ajaxSubmit", "click");

    tester.executeAjaxEvent("fields:ajaxSubmitWithoutProcessing", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "fields:text",
              "fields:textArea",
              "fields:password",
              "fields:select",
              "fields:select2",
              "fields:select2Multiple",
              "fields:checkBox",
              "fields:radioGroup:a",
              "fields:radioGroup:b",
              "fields:checkGroup:a",
              "fields:checkGroup:b",
              "fields:panel");
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "fields:text",
              "fields:textArea",
              "fields:password",
              "fields:select",
              "fields:select2",
              "fields:select2Multiple",
              "fields:checkBox",
              "fields:radioGroup:a",
              "fields:radioGroup:b",
              "fields:checkGroup:a",
              "fields:checkGroup:b",
              "fields:panel",
              "fields:date");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_RootForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("root:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder(
            "root:text", "root:nested:text", "root:wrapper:text", "root:wrapper:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_NestedForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("root:nested:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("root:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_IndependentNestedForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("root:independent:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder("root:independent:text", "root:independent:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_NestedFormInIndependentNestedForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("root:independent:nested:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("root:independent:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_NestedFormInWrapperForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("root:wrapper:nested:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("root:wrapper:text", "root:wrapper:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_OtherFormInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("root:independent:nested:submit", "click");
    FormTester formTester = tester.newFormTester("root:nested");
    formTester.setValue("text", "ok");

    tester.executeAjaxEvent("root:nested:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("root:independent:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_RootFormWithIndependentNestedFormInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("root:independent:submit", "click");
    FormTester formTester = tester.newFormTester("root");
    formTester.setValue("text", "ok");
    formTester.setValue("nested:text", "ok");
    formTester.setValue("wrapper:text", "ok");
    formTester.setValue("wrapper:nested:text", "ok");

    tester.executeAjaxEvent("root:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder("root:independent:text", "root:independent:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_Popup(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("openPopup", "click");

    tester.executeAjaxEvent("popup:container:dialog:footer:save", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("popup:container:dialog:body:form:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_IndependentNestedFormInPopup(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("openPopup", "click");

    tester.executeAjaxEvent("popup:container:dialog:body:form:independent:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder("popup:container:dialog:body:form:independent:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_PopupInForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("host:openPopup", "click");

    tester.executeAjaxEvent("host:popup:container:dialog:footer:save", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("host:popup:container:dialog:body:form:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_IndependentNestedFormInPopupInForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("host:openPopup", "click");

    tester.executeAjaxEvent("host:popup:container:dialog:body:form:independent:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder("host:popup:container:dialog:body:form:independent:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FormWithOpenedPopup(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("host:openPopup", "click");

    tester.executeAjaxEvent("host:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("host:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_Repeaters(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("repeaters:submit", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "repeaters:reused:1:text",
              "repeaters:reused:2:text",
              "repeaters:listView:0:text",
              "repeaters:listView:1:text");
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "repeaters:reused:1:text",
              "repeaters:reused:2:text",
              "repeaters:listView:0:text",
              "repeaters:listView:1:text",
              "repeaters:recreated:1:text",
              "repeaters:recreated:2:text");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_RepeatersWithRefresh(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("repeaters:submitWithRefresh", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder(
            "repeaters:reused:1:text",
            "repeaters:reused:2:text",
            "repeaters:listView:0:text",
            "repeaters:listView:1:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testSubmit_FieldTypes(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.newFormTester("fields").submit("submit");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "fields:text",
              "fields:textArea",
              "fields:password",
              "fields:select",
              "fields:select2",
              "fields:select2Multiple",
              "fields:checkBox",
              "fields:radioGroup:a",
              "fields:radioGroup:b",
              "fields:checkGroup:a",
              "fields:checkGroup:b",
              "fields:panel");
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "fields:text",
              "fields:textArea",
              "fields:password",
              "fields:select",
              "fields:select2",
              "fields:select2Multiple",
              "fields:checkBox",
              "fields:radioGroup:a",
              "fields:radioGroup:b",
              "fields:checkGroup:a",
              "fields:checkGroup:b",
              "fields:panel",
              "fields:date");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxUpdate_FieldInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("updating:updated", "change");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("updating:updated");
    assertThat(tester.isRefreshed("updating"))
        .isEqualTo(FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern));
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FormInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("root:nested:submit", "click");

    tester.clickLink("link");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("root:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_WithoutProcessingInIndependentNestedForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("root:independent:submit", "click");

    tester.executeAjaxEvent("root:independent:submitWithoutProcessing", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder("root:independent:text", "root:independent:nested:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_RepeatersWithoutProcessingWithRefresh(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("repeaters:submitWithRefresh", "click");

    tester.executeAjaxEvent("repeaters:refreshWithoutProcessing", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "repeaters:reused:1:text",
              "repeaters:reused:2:text",
              "repeaters:listView:0:text",
              "repeaters:listView:1:text");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldDisabledWithRefresh(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");

    tester.executeAjaxEvent("state:disable", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results).containsExactlyInAnyOrder("state:text", "state:updated");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_PopupReopened(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("openPopup", "click");
    tester.executeAjaxEvent("popup:container:dialog:footer:save", "click");

    tester.executeAjaxEvent("openPopup", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testSubmit_RepeatersFieldCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("repeaters:submit", "click");
    FormTester formTester = tester.newFormTester("repeaters");
    formTester.setValue("reused:1:text", "ok");

    formTester.submit("plainSubmit");
    List<String> results = tester.getInvalidPaths();

    assertThat(results)
        .containsExactlyInAnyOrder(
            "repeaters:reused:2:text", "repeaters:listView:0:text", "repeaters:listView:1:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxUpdate_FieldStillInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("updated", "ab");

    tester.executeAjaxEvent("state:updated", "change");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxUpdate_FieldCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("updated", "abc");

    tester.executeAjaxEvent("state:updated", "change");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxUpdate_FieldWithoutForm(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThatThrownBy(() -> tester.executeAjaxEvent("aloneUpdated", "change"))
          .isInstanceOf(WicketRuntimeException.class);
    } else {
      tester.executeAjaxEvent("aloneUpdated", "change");
      assertThat(tester.getInvalidPaths()).isEmpty();
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_InputCleared(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");

    tester.clickLink("state:clearInput");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_PanelFieldInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    FormTester formTester = tester.newFormTester("confirmation");
    formTester.setValue("panel:value", "ok");
    formTester.setValue("panel:confirmation", "ko");

    tester.executeAjaxEvent("confirmation:submit", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results)
          .containsExactlyInAnyOrder(
              "confirmation:text", "confirmation:panel", "confirmation:panel:confirmation");
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("confirmation:text", "confirmation:panel:confirmation");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_PanelFieldCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("confirmation:submit", "click");
    FormTester formTester = tester.newFormTester("confirmation");
    formTester.setValue("panel:value", "ok");
    formTester.setValue("panel:confirmation", "ok");

    tester.executeAjaxEvent("confirmation:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).containsExactlyInAnyOrder("confirmation:text");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testPage_Deserialized(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    JavaSerializer serializer = new JavaSerializer(tester.getApplication().getApplicationKey());
    byte[] page = serializer.serialize(tester.getLastRenderedPage());

    tester.startPage((Page) serializer.deserialize(page));
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testPage_DeserializedAndFieldsCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    JavaSerializer serializer = new JavaSerializer(tester.getApplication().getApplicationKey());
    byte[] page = serializer.serialize(tester.getLastRenderedPage());
    tester.startPage((Page) serializer.deserialize(page));
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("text", "ok");
    formTester.setValue("updated", "abc");
    formTester.setValue("disabled", "ok");

    tester.executeAjaxEvent("state:submit", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testPage_Reminder(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    String result = tester.getLastResponseAsString();

    assertThat(result).doesNotContain("is-invalid-reminder");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_Reminder(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("fields:ajaxSubmit", "click");
    String result = tester.getLastResponseAsString();

    assertThat(result).contains("is-invalid-reminder");
    if (FormErrorPattern.FORM_INVALID_FIELD_BEHAVIOR.equals(pattern)) {
      assertThat(result).containsOnlyOnce("'is-invalid-reminder'");
      assertThat(result.lastIndexOf("'is-invalid-reminder'"))
          .isGreaterThan(result.lastIndexOf("classList.toggle('is-invalid',"));
      assertThat(result)
          .contains(".is-invalid:not(:scope :is(.select2-container, vue-date-picker, .modal) *)");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_Reminder(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("link", "click");
    String result = tester.getLastResponseAsString();

    assertThat(result).doesNotContain("is-invalid-reminder");
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_ReminderWithFormRefreshed(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");

    tester.clickLink("state:refresh");
    String result = tester.getLastResponseAsString();

    if (FormErrorPattern.FORM_INVALID_FIELD_BEHAVIOR.equals(pattern)) {
      assertThat(result).containsOnlyOnce("'is-invalid-reminder'");
    } else {
      assertThat(result).doesNotContain("is-invalid-reminder");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_ReminderWithFieldHidden(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("text", "ok");
    formTester.setValue("updated", "abc");
    tester.executeAjaxEvent("state:submit", "click");

    tester.clickLink("state:hide");
    String result = tester.getLastResponseAsString();

    if (FormErrorPattern.FORM_INVALID_FIELD_BEHAVIOR.equals(pattern)) {
      assertThat(result).containsOnlyOnce("'is-invalid-reminder'");
    } else {
      assertThat(result).doesNotContain("is-invalid-reminder");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_AfterInputCleared(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    tester.clickLink("state:clearInput");

    tester.executeAjaxEvent("link", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_AfterFieldDisabled(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    tester.executeAjaxEvent("state:disable", "click");

    tester.executeAjaxEvent("link", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results).containsExactlyInAnyOrder("state:text", "state:updated");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_AfterPopupReopened(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("openPopup", "click");
    tester.executeAjaxEvent("popup:container:dialog:footer:save", "click");
    tester.executeAjaxEvent("openPopup", "click");

    tester.executeAjaxEvent("link", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FormRefreshed(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");

    tester.clickLink("state:refresh");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FormRefreshedAfterSubmitWithClearInput(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submitWithClearInput", "click");

    tester.clickLink("state:refresh");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FormRefreshedAfterFieldStillInvalid(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("updated", "ab");
    tester.executeAjaxEvent("state:updated", "change");

    tester.clickLink("state:refresh");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FormRefreshedAfterFieldCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    FormTester formTester = tester.newFormTester("state");
    formTester.setValue("updated", "abc");
    tester.executeAjaxEvent("state:updated", "change");

    tester.clickLink("state:refresh");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FieldEnabledAgain(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    tester.executeAjaxEvent("state:disable", "click");

    tester.clickLink("state:restore");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FieldEnabledAgainAfterSubmit(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    tester.executeAjaxEvent("state:disable", "click");
    tester.executeAjaxEvent("state:submit", "click");

    tester.clickLink("state:restore");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results).containsExactlyInAnyOrder("state:text", "state:updated");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FieldVisibleAgain(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("state:submit", "click");
    tester.clickLink("state:hide");

    tester.clickLink("state:restore");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).isEmpty();
    } else {
      assertThat(results)
          .containsExactlyInAnyOrder("state:text", "state:updated", "state:disabled");
    }
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldCorrectedWithPageRefresh(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("outcome:submit", "click");
    FormTester formTester = tester.newFormTester("outcome");
    formTester.setValue("text", "ok");
    formTester.setValue("lockable", "ok");

    tester.executeAjaxEvent("outcome:submitWithPageRefresh", "click");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxLink_FieldVisibleAgainAfterFieldCorrected(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);
    tester.executeAjaxEvent("outcome:submit", "click");
    FormTester formTester = tester.newFormTester("outcome");
    formTester.setValue("text", "ok");
    formTester.setValue("lockable", "ok");
    formTester.submit("plainSubmitWithTextHidden");

    tester.clickLink("outcome:showText");
    List<String> results = tester.getInvalidPaths();

    assertThat(results).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(FormErrorPattern.class)
  void testAjaxSubmit_FieldInvalidThenDisabledOnRefresh(FormErrorPattern pattern) {
    tester = new FormErrorTester(pattern);

    tester.executeAjaxEvent("outcome:submitWithLock", "click");
    List<String> results = tester.getInvalidPaths();

    if (FormErrorPattern.FORM_INVALID_DECORATOR_LISTENER.equals(pattern)) {
      assertThat(results).containsExactlyInAnyOrder("outcome:text", "outcome:lockable");
    } else {
      assertThat(results).containsExactlyInAnyOrder("outcome:text");
    }
  }
}
