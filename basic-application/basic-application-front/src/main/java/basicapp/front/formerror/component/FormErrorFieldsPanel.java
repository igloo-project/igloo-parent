package basicapp.front.formerror.component;

import basicapp.back.business.referencedata.model.City;
import basicapp.back.business.referencedata.model.comparator.ReferenceDataComparator;
import basicapp.front.common.form.ReferenceDataAjaxDropDownSingleChoice;
import basicapp.front.common.form.ReferenceDataDropDownMultipleChoice;
import basicapp.front.common.form.ReferenceDataDropDownSingleChoice;
import basicapp.front.formerror.form.FormErrorConfirmationField;
import igloo.vuedatepicker.component.LocalDatePickerVueField;
import igloo.vuedatepicker.component.LocalDateTimeRangePickerVueField;
import igloo.wicket.feedback.FeedbackUtils;
import igloo.wicket.model.CollectionCopyModel;
import igloo.wicket.model.Detachables;
import igloo.wicket.util.DatePattern;
import java.util.ArrayList;
import java.util.List;
import org.apache.wicket.Session;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.form.Check;
import org.apache.wicket.markup.html.form.CheckBox;
import org.apache.wicket.markup.html.form.CheckGroup;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.PasswordTextField;
import org.apache.wicket.markup.html.form.Radio;
import org.apache.wicket.markup.html.form.RadioGroup;
import org.apache.wicket.markup.html.form.TextArea;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.form.upload.FileUploadField;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.iglooproject.functional.Suppliers2;
import org.iglooproject.wicket.more.markup.html.form.DatePicker;
import org.iglooproject.wicket.more.markup.html.model.GenericReferenceDataModel;
import org.iglooproject.wicket.more.model.GenericEntityModel;

public class FormErrorFieldsPanel extends Panel {

  private static final long serialVersionUID = 1L;

  private static final List<String> CHOICES = List.of("A", "B");

  private final IModel<City> cityModel = new GenericEntityModel<>();

  private final IModel<City> ajaxCityModel = new GenericEntityModel<>();

  private final IModel<List<City>> citiesModel =
      CollectionCopyModel.custom(Suppliers2.<City>arrayListAsList(), GenericEntityModel.factory());

  public FormErrorFieldsPanel(String id) {
    super(id);

    add(
        new Form<Void>("form")
            .add(
                new TextField<>("text", Model.of("")).setLabel(Model.of("Texte")).setRequired(true),
                new TextArea<>("textArea", Model.of(""))
                    .setLabel(Model.of("Texte long"))
                    .setRequired(true),
                new PasswordTextField("password", Model.of(""))
                    .setLabel(Model.of("Mot de passe"))
                    .setRequired(true),
                new TextField<>("number", Model.of(), Integer.class)
                    .setLabel(Model.of("Nombre"))
                    .setRequired(true),
                new TextField<>("inputGroup", Model.of(""))
                    .setLabel(Model.of("Groupe avec icône"))
                    .setRequired(true),
                new TextField<>("floating", Model.of(""))
                    .setLabel(Model.of("Label flottant"))
                    .setRequired(true),
                new DropDownChoice<>("select", Model.of(), CHOICES)
                    .setNullValid(true)
                    .setLabel(Model.of("Select natif"))
                    .setRequired(true),
                new ReferenceDataDropDownSingleChoice<>(
                        "select2",
                        cityModel,
                        new GenericReferenceDataModel<>(City.class, ReferenceDataComparator.get())
                            .map(cities -> cities.stream().limit(3).toList()))
                    .setLabel(Model.of("Select2"))
                    .setRequired(true),
                new ReferenceDataDropDownMultipleChoice<>(
                        "select2Multiple",
                        citiesModel,
                        Suppliers2.<City>arrayListAsList(),
                        new GenericReferenceDataModel<>(City.class, ReferenceDataComparator.get())
                            .map(cities -> cities.stream().limit(3).toList()))
                    .setLabel(Model.of("Select2 multiple"))
                    .setRequired(true),
                new ReferenceDataAjaxDropDownSingleChoice<>(
                        "select2Ajax", ajaxCityModel, City.class)
                    .setLabel(Model.of("Select2 Ajax"))
                    .setRequired(true),
                new LocalDatePickerVueField("date", Model.of())
                    .setLabel(Model.of("Datepicker Vue"))
                    .setRequired(true),
                new LocalDateTimeRangePickerVueField("dateTimeRange", Model.of(), Model.of())
                    .setLabel(Model.of("Datepicker Vue (période)"))
                    .setRequired(true),
                new DatePicker("jqueryUiDate", Model.of(), DatePattern.SHORT_DATE)
                    .setLabel(Model.of("Datepicker jQuery UI"))
                    .setRequired(true),
                new FileUploadField("file").setLabel(Model.of("Fichier")).setRequired(true),
                new CheckBox("checkBox", Model.of(false))
                    .setLabel(Model.of("Case à cocher"))
                    .add(validatable -> {
                      if (!Boolean.TRUE.equals(validatable.getValue())) {
                        validatable.error(_ -> "La case « Case à cocher » doit être cochée.");
                      }
                    }),
                new RadioGroup<>("radioGroup", Model.<String>of())
                    .setLabel(Model.of("RadioGroup"))
                    .setRequired(true)
                    .add(
                        new Radio<>("a", Model.of("A")).setLabel(Model.of("A")),
                        new Radio<>("b", Model.of("B")).setLabel(Model.of("B"))),
                new CheckGroup<>("checkGroup", new ArrayList<String>())
                    .setLabel(Model.of("CheckGroup"))
                    .setRequired(true)
                    .add(
                        new Check<>("a", Model.of("A")).setLabel(Model.of("A")),
                        new Check<>("b", Model.of("B")).setLabel(Model.of("B"))),
                new FormErrorConfirmationField("panel", Model.of(""))
                    .setLabel(Model.of("FormComponentPanel")),
                new TextField<>("optional", Model.of("")).setLabel(Model.of("Facultatif")),
                new TextField<>("disabled", Model.of(""))
                    .setLabel(Model.of("Désactivé"))
                    .setRequired(true)
                    .setEnabled(false),
                new FormErrorSubmitButton("submit"),
                new FormErrorAjaxButton("submitWithoutProcessing") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onSubmit(AjaxRequestTarget target) {
                    Session.get().info("Formulaire envoyé sans validation.");
                    FeedbackUtils.refreshFeedback(target, getPage());
                  }
                }.setDefaultFormProcessing(false),
                new FormErrorAjaxButton("ajaxSubmit")));
  }

  @Override
  protected void onDetach() {
    super.onDetach();
    Detachables.detach(cityModel, ajaxCityModel, citiesModel);
  }
}
