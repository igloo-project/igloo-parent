package basicapp.front.formerror.component;

import basicapp.front.formerror.popup.FormErrorPopup;
import igloo.bootstrap.modal.AjaxModalOpenBehavior;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Panel;
import org.iglooproject.wicket.more.markup.html.form.IndependentNestedForm;
import org.iglooproject.wicket.more.markup.html.link.BlankLink;
import org.wicketstuff.wiquery.core.events.MouseEvent;

public class FormErrorPopupsPanel extends Panel {

  private static final long serialVersionUID = 1L;

  public FormErrorPopupsPanel(String id) {
    super(id);

    FormErrorPopup formPopup = new FormErrorPopup("formPopup", new Form<>("form"));
    FormErrorPopup independentNestedFormPopup =
        new FormErrorPopup("independentNestedFormPopup", new IndependentNestedForm<>("form"));
    FormErrorPopup hostPopup = new FormErrorPopup("popup", new IndependentNestedForm<>("form"));

    add(
        formPopup,
        independentNestedFormPopup,
        new BlankLink("openFormPopup").add(new AjaxModalOpenBehavior(formPopup, MouseEvent.CLICK)),
        new BlankLink("openIndependentNestedFormPopup")
            .add(new AjaxModalOpenBehavior(independentNestedFormPopup, MouseEvent.CLICK)),
        new Form<Void>("host")
            .add(
                hostPopup,
                new FormErrorSamplePanel("sample"),
                new BlankLink("openPopup")
                    .add(new AjaxModalOpenBehavior(hostPopup, MouseEvent.CLICK))));
  }
}
