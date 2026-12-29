package basicapp.front.formerror.component;

import igloo.vuedatepicker.component.LocalDatePickerVueField;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;
import org.iglooproject.wicket.more.markup.html.form.BooleanDropDownSingleChoice;

public class FormErrorSamplePanel extends Panel {

  private static final long serialVersionUID = 1L;

  public FormErrorSamplePanel(String id) {
    super(id);

    add(
        new TextField<>("text", Model.of("")).setLabel(Model.of("Texte")).setRequired(true),
        new BooleanDropDownSingleChoice("select2", Model.of())
            .setLabel(Model.of("Select2"))
            .setRequired(true),
        new LocalDatePickerVueField("date", Model.of())
            .setLabel(Model.of("Date"))
            .setRequired(true),
        new FormErrorSubmitButton("submit"),
        new FormErrorAjaxButton("ajaxSubmit"));
  }
}
