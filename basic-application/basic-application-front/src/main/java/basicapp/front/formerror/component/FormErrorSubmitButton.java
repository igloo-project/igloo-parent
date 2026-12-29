package basicapp.front.formerror.component;

import org.apache.wicket.Session;
import org.apache.wicket.markup.html.form.Button;

public class FormErrorSubmitButton extends Button {

  private static final long serialVersionUID = 1L;

  public FormErrorSubmitButton(String id) {
    super(id);
  }

  @Override
  public void onSubmit() {
    Session.get().success("Formulaire valide (sans Ajax) : " + getForm().getPageRelativePath());
  }
}
