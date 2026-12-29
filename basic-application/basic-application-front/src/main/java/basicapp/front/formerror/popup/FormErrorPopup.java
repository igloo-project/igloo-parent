package basicapp.front.formerror.popup;

import basicapp.front.formerror.component.FormErrorAjaxButton;
import basicapp.front.formerror.component.FormErrorSamplePanel;
import igloo.bootstrap.modal.AbstractAjaxModalPopupPanel;
import igloo.wicket.component.CoreLabel;
import igloo.wicket.markup.html.panel.DelegatedMarkupPanel;
import org.apache.wicket.Component;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.iglooproject.wicket.more.markup.html.form.IndependentNestedForm;
import org.iglooproject.wicket.more.markup.html.link.BlankLink;

public class FormErrorPopup extends AbstractAjaxModalPopupPanel<Void> {

  private static final long serialVersionUID = 1L;

  private final Form<Void> form;

  public FormErrorPopup(String id, Form<Void> form) {
    super(id, new Model<>());
    this.form = form;
  }

  @Override
  protected Component createHeader(String wicketId) {
    return new CoreLabel(wicketId, form.getClass().getSimpleName());
  }

  @Override
  protected Component createBody(String wicketId) {
    return new DelegatedMarkupPanel(wicketId, FormErrorPopup.class)
        .add(
            form.add(
                new FormErrorSamplePanel("sample"),
                new IndependentNestedForm<Void>("independent")
                    .add(new FormErrorSamplePanel("sample")),
                new Form<Void>("nested").add(new FormErrorSamplePanel("sample"))));
  }

  @Override
  protected Component createFooter(String wicketId) {
    BlankLink cancel = new BlankLink("cancel");
    addCancelBehavior(cancel);
    return new DelegatedMarkupPanel(wicketId, FormErrorPopup.class)
        .add(cancel, new FormErrorAjaxButton("save", form));
  }
}
