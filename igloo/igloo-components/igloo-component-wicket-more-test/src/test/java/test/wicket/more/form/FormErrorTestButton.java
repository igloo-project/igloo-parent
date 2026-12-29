package test.wicket.more.form;

import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.form.Form;

class FormErrorTestButton extends AjaxButton {

  private static final long serialVersionUID = 1L;

  FormErrorTestButton(String id) {
    super(id);
  }

  FormErrorTestButton(String id, Form<?> form) {
    super(id, form);
  }

  @Override
  protected void onSubmit(AjaxRequestTarget target) {
    target.add(getPage().get("feedback"));
  }

  @Override
  protected void onError(AjaxRequestTarget target) {
    target.add(getPage().get("feedback"));
  }
}
