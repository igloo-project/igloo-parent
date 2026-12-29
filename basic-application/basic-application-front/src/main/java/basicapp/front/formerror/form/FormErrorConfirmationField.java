package basicapp.front.formerror.form;

import org.apache.wicket.markup.html.form.FormComponentPanel;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

public class FormErrorConfirmationField extends FormComponentPanel<String> {

  private static final long serialVersionUID = 1L;

  private final TextField<String> value = new TextField<>("value", Model.of(""));

  private final TextField<String> confirmation = new TextField<>("confirmation", Model.of(""));

  public FormErrorConfirmationField(String id, IModel<String> model) {
    super(id, model);

    add(
        value.setLabel(Model.of("Valeur")).setRequired(true),
        confirmation.setLabel(Model.of("Confirmation")).setRequired(true));

    add(validatable -> {
      if (!validatable.getValue().equals(confirmation.getConvertedInput())) {
        confirmation.error("Les deux valeurs du FormComponentPanel doivent être identiques.");
      }
    });
  }

  @Override
  public void convertInput() {
    setConvertedInput(value.getConvertedInput());
  }
}
