package igloo.wicket.behavior;

import org.apache.wicket.Component;
import org.apache.wicket.MetaDataKey;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.event.IEvent;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.markup.html.form.Check;
import org.apache.wicket.markup.html.form.CheckGroup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.markup.html.form.IFormSubmittingComponent;
import org.apache.wicket.markup.html.form.Radio;
import org.apache.wicket.markup.html.form.RadioGroup;
import org.apache.wicket.markup.html.form.validation.AbstractFormValidator;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.visit.ClassVisitFilter;
import org.apache.wicket.util.visit.IVisitor;
import org.apache.wicket.util.visit.Visits;

/// Shows a field in error by setting `is-invalid` on its tag. Added to every field by [#init].
///
/// A field is shown invalid if it is in error, visible and enabled. The error is remembered until
/// the next submit of its form, or [#clear]: changing the value is not enough.
///
/// The class is written in the markup when the field is rendered, and toggled by script on Ajax
/// requests: the form does not need to be refreshed.
public class FormInvalidFieldBehavior extends Behavior {

  private static final long serialVersionUID = 1L;

  // Only the tags of the fields of the reminder count: Select2 and the Vue datepicker copy
  // is-invalid inside their own markup, where it may be outdated, and a modal is only inside a
  // reminder when closed
  private static final String JS_UPDATE_INVALID_REMINDER =
      """
      document.querySelectorAll('.form-decorator-invalid-reminder').forEach(reminder =>
        reminder.classList.toggle('is-invalid-reminder', reminder.querySelector(
          '.is-invalid:not(:scope :is(.select2-container, vue-date-picker, .modal) *)') !== null));
      """;

  // Remembers the error, as Wicket drops its messages once rendered. Held by the group for Radio
  // and Check
  private static final MetaDataKey<Boolean> INVALID = new MetaDataKey<>() {};

  // What the browser is supposed to show: avoids sending scripts when nothing changed
  private boolean displayedInvalid;

  public static void init(WebApplication application) {
    application
        .getComponentInstantiationListeners()
        .add(component -> {
          switch (component) {
            case Form<?> form -> form.add(new FormResetValidator());
            case IFormSubmittingComponent _, RadioGroup<?> _, CheckGroup<?> _ -> {}
            case FormComponent<?> _, Radio<?> _, Check<?> _ ->
                component.add(new FormInvalidFieldBehavior());
            default -> {}
          }
        });
  }

  /// Forgets the errors of the fields, e.g. when a popup is opened again. No effect in the request
  /// that creates them (`onError`): their messages are still there.
  ///
  /// Too late to send the script when called from an `AjaxRequestTarget.IListener`: refresh the
  /// fields too, or they stay invalid until the next Ajax request.
  public static void clear(Component component) {
    Visits.visitPostOrder(
        component,
        (IVisitor<FormComponent<?>, Void>)
            (formComponent, _) -> formComponent.setMetaData(INVALID, null),
        new ClassVisitFilter(FormComponent.class));
  }

  @Override
  public void bind(Component component) {
    super.bind(component);
    component.setOutputMarkupId(true);
  }

  @Override
  public void onComponentTag(Component component, ComponentTag tag) {
    super.onComponentTag(component, tag);
    updateInvalid(component);
    if (displayedInvalid) {
      tag.append("class", "is-invalid", " ");
    }
  }

  @Override
  public void onEvent(Component component, IEvent<?> event) {
    super.onEvent(component, event);
    // Received by every field of the page on every Ajax request, whatever the action
    if (!(event.getPayload() instanceof AjaxRequestTarget target)) {
      return;
    }
    Form<?> form = component.findParent(Form.class);
    boolean previouslyDisplayedInvalid = displayedInvalid;
    updateInvalid(component);
    // Always sent on submit, like the error messages: the previous response may have been lost
    if (displayedInvalid != previouslyDisplayedInvalid || (form != null && form.isSubmitted())) {
      // Prepended to run before the components are replaced: a field refreshed by this request is
      // rendered later, its markup is more up to date than this script
      target.prependJavaScript(
          "document.getElementById('%s')?.classList.toggle('is-invalid', %s);"
              .formatted(component.getMarkupId(), displayedInvalid));
      target.getHeaderResponse().render(OnDomReadyHeaderItem.forScript(JS_UPDATE_INVALID_REMINDER));
    }
  }

  @Override
  public void renderHead(Component component, IHeaderResponse response) {
    super.renderHead(component, response);
    updateInvalid(component);
    if (displayedInvalid) {
      response.render(OnDomReadyHeaderItem.forScript(JS_UPDATE_INVALID_REMINDER));
    }
  }

  private void updateInvalid(Component component) {
    FormComponent<?> formComponent = getFormComponent(component);
    // Without form, no submit would ever forget the error
    if (formComponent == null || formComponent.findParent(Form.class) == null) {
      return;
    }
    if (formComponent.hasErrorMessage()) {
      formComponent.setMetaData(INVALID, true);
    }
    displayedInvalid =
        formComponent.getMetaData(INVALID) != null
            && formComponent.isVisibleInHierarchy()
            && formComponent.isEnabledInHierarchy();
  }

  private FormComponent<?> getFormComponent(Component component) {
    return switch (component) {
      case Radio<?> radio -> radio.findParent(RadioGroup.class);
      case Check<?> check -> check.findParent(CheckGroup.class);
      default -> (FormComponent<?>) component;
    };
  }

  /// Forgets the previous errors when the form is submitted; the new ones are then read from the
  /// messages. Not run by the buttons without default form processing: the errors are kept.
  private static class FormResetValidator extends AbstractFormValidator {

    private static final long serialVersionUID = 1L;

    @Override
    public FormComponent<?>[] getDependentFormComponents() {
      // With dependent fields, Wicket would skip this validator when one of them is invalid
      return new FormComponent<?>[0];
    }

    @Override
    public void validate(Form<?> form) {
      form.visitFormComponents((formComponent, _) -> {
        // Not the fields of the nested forms: they have their own validator, run if submitted
        if (formComponent.getForm() == form) {
          formComponent.setMetaData(INVALID, null);
        }
      });
    }
  }
}
