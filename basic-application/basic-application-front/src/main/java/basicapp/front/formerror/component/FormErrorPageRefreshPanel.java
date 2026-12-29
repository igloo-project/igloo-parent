package basicapp.front.formerror.component;

import basicapp.front.formerror.page.FormErrorPage;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;

public class FormErrorPageRefreshPanel extends Panel {

  private static final long serialVersionUID = 1L;

  public FormErrorPageRefreshPanel(String id) {
    super(id);

    add(
        new Form<Void>("form")
            .add(
                new TextField<>("text", Model.of("")).setLabel(Model.of("Texte")).setRequired(true),
                new FormErrorAjaxButton("submitWithPageRefresh") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onSubmit(AjaxRequestTarget target) {
                    super.onSubmit(target);
                    target.add(getPage());
                  }
                },
                new FormErrorAjaxButton("submitWithNewPage") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onSubmit(AjaxRequestTarget target) {
                    super.onSubmit(target);
                    setResponsePage(FormErrorPage.class);
                  }
                }));
  }
}
