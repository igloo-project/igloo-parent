package test.wicket.more.form;

import igloo.bootstrap.modal.AjaxModalOpenBehavior;
import igloo.vuedatepicker.component.LocalDatePickerVueField;
import igloo.wicket.behavior.FormInvalidFieldBehavior;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Button;
import org.apache.wicket.markup.html.form.Check;
import org.apache.wicket.markup.html.form.CheckBox;
import org.apache.wicket.markup.html.form.CheckGroup;
import org.apache.wicket.markup.html.form.ChoiceRenderer;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponentPanel;
import org.apache.wicket.markup.html.form.PasswordTextField;
import org.apache.wicket.markup.html.form.Radio;
import org.apache.wicket.markup.html.form.RadioGroup;
import org.apache.wicket.markup.html.form.TextArea;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.markup.repeater.Item;
import org.apache.wicket.markup.repeater.ReuseIfModelsEqualStrategy;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;
import org.apache.wicket.validation.validator.StringValidator;
import org.iglooproject.functional.Suppliers2;
import org.iglooproject.wicket.more.ajax.AjaxListeners;
import org.iglooproject.wicket.more.common.behavior.UpdateOnChangeAjaxEventBehavior;
import org.iglooproject.wicket.more.markup.html.form.IndependentNestedForm;
import org.iglooproject.wicket.more.markup.html.link.BlankLink;
import org.iglooproject.wicket.more.markup.html.select2.GenericSelect2DropDownMultipleChoice;
import org.iglooproject.wicket.more.markup.html.select2.GenericSelect2DropDownSingleChoice;
import org.iglooproject.wicket.more.markup.repeater.collection.CollectionView;
import org.wicketstuff.wiquery.core.events.MouseEvent;

public class FormErrorTestPage extends WebPage {

  private static final long serialVersionUID = 1L;

  private static final List<String> CHOICES = List.of("a", "b");

  public FormErrorTestPage() {
    RadioGroup<String> elsewhere = new RadioGroup<>("elsewhere", Model.of());

    add(
        new FeedbackPanel("feedback").setOutputMarkupId(true),
        new CheckBox("alone", Model.of(false)),
        new TextField<>("aloneUpdated", Model.of(""))
            .setRequired(true)
            .add(
                new AjaxFormComponentUpdatingBehavior("change") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onUpdate(AjaxRequestTarget target) {
                    // Nothing to do
                  }
                }),
        new AjaxLink<Void>("link") {
          private static final long serialVersionUID = 1L;

          @Override
          public void onClick(AjaxRequestTarget target) {
            // Nothing to do
          }
        },
        new Form<Void>("fields")
            .add(
                new TextField<>("text", Model.of("")).setRequired(true),
                new TextArea<>("textArea", Model.of("")).setRequired(true),
                new PasswordTextField("password", Model.of("")).setRequired(true),
                new DropDownChoice<>("select", Model.of(), CHOICES).setRequired(true),
                new GenericSelect2DropDownSingleChoice<>(
                    "select2", Model.<String>of(), Model.ofList(CHOICES), new ChoiceRenderer<>()) {
                  private static final long serialVersionUID = 1L;
                }.setRequired(true),
                new Select2Multiple("select2Multiple").setRequired(true),
                new CheckBox("checkBox", Model.of(false))
                    .add(validatable -> {
                      if (!Boolean.TRUE.equals(validatable.getValue())) {
                        validatable.error(_ -> "unchecked");
                      }
                    }),
                new RadioGroup<>("radioGroup", Model.<String>of())
                    .setRequired(true)
                    .add(new Radio<>("a", Model.of("a")), new Radio<>("b", Model.of("b"))),
                new CheckGroup<>("checkGroup", new ArrayList<String>())
                    .setRequired(true)
                    .add(new Check<>("a", Model.of("a")), new Check<>("b", Model.of("b"))),
                new EmptyFormComponentPanel("panel").setRequired(true),
                new LocalDatePickerVueField("date", Model.of()).setRequired(true),
                new TextField<>("optional", Model.of("")),
                new TextField<>("disabled", Model.of("")).setRequired(true).setEnabled(false),
                new TextField<>("hidden", Model.of("")).setRequired(true).setVisible(false),
                elsewhere,
                new Radio<>("radioElsewhere", Model.of("a"), elsewhere),
                new Button("submit"),
                new FormErrorTestButton("ajaxSubmit"),
                new FormErrorTestButton("ajaxSubmitWithoutProcessing")
                    .setDefaultFormProcessing(false)),
        new TestForm("root")
            .add(
                new TestForm("nested"),
                new IndependentNestedForm<Void>("independent")
                    .add(
                        new TextField<>("text", Model.of("")).setRequired(true),
                        new FormErrorTestButton("submit"),
                        new FormErrorTestButton("submitWithoutProcessing")
                            .setDefaultFormProcessing(false),
                        new TestForm("nested")),
                new TestForm("wrapper") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected boolean wantSubmitOnNestedFormSubmit() {
                    return true;
                  }
                }.add(new TestForm("nested"))),
        new Form<Void>("repeaters")
            .add(
                new CollectionView<>("reused", Model.ofList(CHOICES), Model::of) {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void populateItem(Item<String> item) {
                    item.add(new TextField<>("text", Model.of("")).setRequired(true));
                  }
                }.setItemReuseStrategy(ReuseIfModelsEqualStrategy.getInstance()),
                new CollectionView<>("recreated", Model.ofList(CHOICES), Model::of) {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void populateItem(Item<String> item) {
                    item.add(new TextField<>("text", Model.of("")).setRequired(true));
                  }
                },
                new ListView<>("listView", CHOICES) {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void populateItem(ListItem<String> item) {
                    item.add(new TextField<>("text", Model.of("")).setRequired(true));
                  }
                }.setReuseItems(true),
                new FormErrorTestButton("submit"),
                new Button("plainSubmit"),
                new FormErrorTestButton("refreshWithoutProcessing") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onSubmit(AjaxRequestTarget target) {
                    super.onSubmit(target);
                    target.add(getForm());
                  }
                }.setDefaultFormProcessing(false),
                new FormErrorTestButton("submitWithRefresh") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onError(AjaxRequestTarget target) {
                    super.onError(target);
                    target.add(getForm());
                  }
                })
            .setOutputMarkupId(true),
        new TestForm("updating")
            .add(
                new TextField<>("updated", Model.of(""))
                    .setRequired(true)
                    .add(
                        new AjaxFormComponentUpdatingBehavior("change") {
                          private static final long serialVersionUID = 1L;

                          @Override
                          protected void onUpdate(AjaxRequestTarget target) {
                            // Nothing to do
                          }
                        })));

    Form<Void> stateForm = new TestForm("state");
    TextField<String> stateText = new TextField<>("updated", Model.of(""));
    TextField<String> disabled = new TextField<>("disabled", Model.of(""));
    add(
        stateForm.add(
            stateText.setRequired(true),
            disabled.setRequired(true),
            new FormErrorTestButton("disable") {
              private static final long serialVersionUID = 1L;

              @Override
              protected void onSubmit(AjaxRequestTarget target) {
                disabled.setEnabled(false);
                target.add(getForm());
              }
            }.setDefaultFormProcessing(false),
            new AjaxLink<Void>("clearInput") {
              private static final long serialVersionUID = 1L;

              @Override
              public void onClick(AjaxRequestTarget target) {
                stateForm.clearInput();
                FormInvalidFieldBehavior.clear(stateForm);
                target.add(stateForm);
              }
            },
            new FormErrorTestButton("submitWithClearInput") {
              private static final long serialVersionUID = 1L;

              @Override
              protected void onError(AjaxRequestTarget target) {
                super.onError(target);
                AjaxListeners.add(target, AjaxListeners.clearInput(getForm()));
              }
            },
            new AjaxLink<Void>("hide") {
              private static final long serialVersionUID = 1L;

              @Override
              public void onClick(AjaxRequestTarget target) {
                disabled.setVisible(false);
                target.add(stateForm);
              }
            },
            new AjaxLink<Void>("restore") {
              private static final long serialVersionUID = 1L;

              @Override
              public void onClick(AjaxRequestTarget target) {
                disabled.setEnabled(true).setVisible(true);
                target.add(stateForm);
              }
            },
            new AjaxLink<Void>("refresh") {
              private static final long serialVersionUID = 1L;

              @Override
              public void onClick(AjaxRequestTarget target) {
                target.add(stateForm);
              }
            }));
    stateText.add(new UpdateOnChangeAjaxEventBehavior());
    stateText.add(StringValidator.minimumLength(3));

    Form<Void> outcomeForm = new TestForm("outcome");
    Model<Boolean> lockedModel = Model.of(false);
    add(
        outcomeForm.add(
            new TextField<>("lockable", Model.of("")) {
              private static final long serialVersionUID = 1L;

              @Override
              protected void onConfigure() {
                super.onConfigure();
                setEnabled(!lockedModel.getObject());
              }
            }.setRequired(true),
            new FormErrorTestButton("submitWithPageRefresh") {
              private static final long serialVersionUID = 1L;

              @Override
              protected void onSubmit(AjaxRequestTarget target) {
                target.add(getPage());
              }
            },
            new FormErrorTestButton("submitWithLock") {
              private static final long serialVersionUID = 1L;

              @Override
              protected void onError(AjaxRequestTarget target) {
                super.onError(target);
                lockedModel.setObject(true);
                target.add(getForm());
              }
            },
            new Button("plainSubmitWithTextHidden") {
              private static final long serialVersionUID = 1L;

              @Override
              public void onSubmit() {
                outcomeForm.get("text").setVisible(false);
              }
            },
            new AjaxLink<Void>("showText") {
              private static final long serialVersionUID = 1L;

              @Override
              public void onClick(AjaxRequestTarget target) {
                outcomeForm.get("text").setVisible(true);
                target.add(outcomeForm);
              }
            }));

    add(new TestForm("confirmation").add(new ConfirmationFormComponentPanel("panel")));

    FormErrorTestPopup popup = new FormErrorTestPopup("popup", new Form<>("form"));
    FormErrorTestPopup popupInForm =
        new FormErrorTestPopup("popup", new IndependentNestedForm<>("form"));
    add(
        popup,
        new BlankLink("openPopup").add(new AjaxModalOpenBehavior(popup, MouseEvent.CLICK)),
        new TestForm("host")
            .add(
                popupInForm,
                new BlankLink("openPopup")
                    .add(new AjaxModalOpenBehavior(popupInForm, MouseEvent.CLICK))));
  }

  private static class TestForm extends Form<Void> {

    private static final long serialVersionUID = 1L;

    TestForm(String id) {
      super(id);
      setOutputMarkupId(true);
      add(
          new TextField<>("text", Model.of("")).setRequired(true),
          new FormErrorTestButton("submit"));
    }
  }

  private static class EmptyFormComponentPanel extends FormComponentPanel<Serializable> {

    private static final long serialVersionUID = 1L;

    EmptyFormComponentPanel(String id) {
      super(id, new Model<>());
      add(new TextField<>("inner", Model.of("")));
    }

    @Override
    public boolean checkRequired() {
      return false;
    }
  }

  private static class ConfirmationFormComponentPanel extends FormComponentPanel<String> {

    private static final long serialVersionUID = 1L;

    private final TextField<String> value = new TextField<>("value", Model.of(""));

    ConfirmationFormComponentPanel(String id) {
      super(id, Model.of(""));
      TextField<String> confirmation = new TextField<>("confirmation", Model.of(""));
      add(value.setRequired(true), confirmation.setRequired(true));
      add(validatable -> {
        if (!validatable.getValue().equals(confirmation.getConvertedInput())) {
          confirmation.error("confirmation");
        }
      });
    }

    @Override
    public void convertInput() {
      setConvertedInput(value.getConvertedInput());
    }
  }

  private static class Select2Multiple extends GenericSelect2DropDownMultipleChoice<String> {

    private static final long serialVersionUID = 1L;

    Select2Multiple(String id) {
      super(
          id,
          new ListModel<String>(new ArrayList<>()),
          Suppliers2.<String>arrayListAsList(),
          Model.ofList(CHOICES),
          new ChoiceRenderer<>());
    }
  }
}
