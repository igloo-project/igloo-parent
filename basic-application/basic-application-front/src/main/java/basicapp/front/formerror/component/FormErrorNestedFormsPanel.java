package basicapp.front.formerror.component;

import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Panel;
import org.iglooproject.wicket.more.markup.html.form.IndependentNestedForm;

public class FormErrorNestedFormsPanel extends Panel {

  private static final long serialVersionUID = 1L;

  public FormErrorNestedFormsPanel(String id) {
    super(id);

    add(
        new Form<Void>("root")
            .add(
                new FormErrorSamplePanel("sample"),
                new Form<Void>("nested").add(new FormErrorSamplePanel("sample")),
                new IndependentNestedForm<Void>("independent")
                    .add(
                        new FormErrorSamplePanel("sample"),
                        new Form<Void>("nested").add(new FormErrorSamplePanel("sample"))),
                new Form<Void>("wrapper") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected boolean wantSubmitOnNestedFormSubmit() {
                    return true;
                  }
                }.add(
                    new FormErrorSamplePanel("sample"),
                    new Form<Void>("nested").add(new FormErrorSamplePanel("sample")))));
  }
}
