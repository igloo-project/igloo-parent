package basicapp.front.formerror.component;

import igloo.wicket.feedback.FeedbackUtils;
import org.apache.wicket.Session;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.form.Form;

public class FormErrorAjaxButton extends AjaxButton {

  private static final long serialVersionUID = 1L;

  public FormErrorAjaxButton(String id) {
    super(id);
  }

  public FormErrorAjaxButton(String id, Form<?> form) {
    super(id, form);
  }

  @Override
  protected void onSubmit(AjaxRequestTarget target) {
    Session.get().success("Formulaire valide (Ajax) : " + getForm().getPageRelativePath());
    FeedbackUtils.refreshFeedback(target, getPage());
  }

  @Override
  protected void onError(AjaxRequestTarget target) {
    FeedbackUtils.refreshFeedback(target, getPage());
  }
}
