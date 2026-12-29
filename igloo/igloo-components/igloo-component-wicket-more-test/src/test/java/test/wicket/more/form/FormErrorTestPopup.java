package test.wicket.more.form;

import igloo.bootstrap.modal.AbstractAjaxModalPopupPanel;
import igloo.wicket.component.CoreLabel;
import igloo.wicket.markup.html.panel.DelegatedMarkupPanel;
import org.apache.wicket.Component;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.Model;
import org.iglooproject.wicket.more.markup.html.form.IndependentNestedForm;
import org.iglooproject.wicket.more.markup.html.link.BlankLink;

class FormErrorTestPopup extends AbstractAjaxModalPopupPanel<String> {

  private static final long serialVersionUID = 1L;

  private final Form<Void> form;

  FormErrorTestPopup(String id, Form<Void> form) {
    super(id, Model.of());
    this.form = form;
  }

  @Override
  protected Component createHeader(String wicketId) {
    return new CoreLabel(wicketId, Model.of("popup"));
  }

  @Override
  protected Component createBody(String wicketId) {
    return new DelegatedMarkupPanel(wicketId, FormErrorTestPopup.class)
        .add(
            form.add(
                new TextField<>("text", Model.of("")).setRequired(true),
                new IndependentNestedForm<Void>("independent")
                    .add(
                        new TextField<>("text", Model.of("")).setRequired(true),
                        new FormErrorTestButton("submit"))));
  }

  @Override
  protected Component createFooter(String wicketId) {
    BlankLink cancel = new BlankLink("cancel");
    addCancelBehavior(cancel);
    return new DelegatedMarkupPanel(wicketId, FormErrorTestPopup.class)
        .add(cancel, new FormErrorTestButton("save", form));
  }
}
