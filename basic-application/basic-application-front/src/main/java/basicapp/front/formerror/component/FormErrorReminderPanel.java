package basicapp.front.formerror.component;

import basicapp.back.business.referencedata.model.City;
import basicapp.back.business.referencedata.model.comparator.ReferenceDataComparator;
import basicapp.front.common.form.ReferenceDataDropDownSingleChoice;
import basicapp.front.formerror.popup.FormErrorPopup;
import igloo.bootstrap.modal.AjaxModalOpenBehavior;
import igloo.wicket.model.Detachables;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.iglooproject.wicket.more.markup.html.form.IndependentNestedForm;
import org.iglooproject.wicket.more.markup.html.link.BlankLink;
import org.iglooproject.wicket.more.markup.html.model.GenericReferenceDataModel;
import org.iglooproject.wicket.more.model.GenericEntityModel;
import org.wicketstuff.wiquery.core.events.MouseEvent;

public class FormErrorReminderPanel extends Panel {

  private static final long serialVersionUID = 1L;

  private final IModel<City> cityModel = new GenericEntityModel<>();

  public FormErrorReminderPanel(String id) {
    super(id);

    FormErrorPopup popup = new FormErrorPopup("popup", new IndependentNestedForm<>("form"));

    add(
        new Form<Void>("form")
            .add(
                new TextField<>("text", Model.of("")).setLabel(Model.of("Texte")).setRequired(true),
                new ReferenceDataDropDownSingleChoice<>(
                        "select2",
                        cityModel,
                        new GenericReferenceDataModel<>(City.class, ReferenceDataComparator.get())
                            .map(cities -> cities.stream().limit(3).toList()))
                    .setLabel(Model.of("Select2"))
                    .setRequired(true),
                new TextField<>("cell1", Model.of(""))
                    .setLabel(Model.of("Cellule 1"))
                    .setRequired(true),
                new TextField<>("cell2", Model.of(""))
                    .setLabel(Model.of("Cellule 2"))
                    .setRequired(true),
                popup,
                new BlankLink("openPopup").add(new AjaxModalOpenBehavior(popup, MouseEvent.CLICK)),
                new FormErrorSubmitButton("submit"),
                new FormErrorAjaxButton("ajaxSubmit")));
  }

  @Override
  protected void onDetach() {
    super.onDetach();
    Detachables.detach(cityModel);
  }
}
