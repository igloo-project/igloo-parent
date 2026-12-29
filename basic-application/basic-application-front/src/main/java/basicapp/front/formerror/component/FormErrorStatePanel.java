package basicapp.front.formerror.component;

import igloo.wicket.behavior.FormInvalidFieldBehavior;
import igloo.wicket.component.EnclosureContainer;
import igloo.wicket.condition.Condition;
import java.util.List;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.iglooproject.wicket.more.ajax.AjaxListeners;
import org.iglooproject.wicket.more.common.behavior.UpdateOnChangeAjaxEventBehavior;

public class FormErrorStatePanel extends Panel {

  private static final long serialVersionUID = 1L;

  private static final String TYPE_OTHER = "Autre";

  private static final List<String> TYPES = List.of("Formation", TYPE_OTHER);

  public FormErrorStatePanel(String id) {
    super(id);

    TextField<String> disabled = new TextField<>("disabled", Model.of(""));
    TextField<String> hidden = new TextField<>("hidden", Model.of(""));
    TextField<String> hiddenCleared = new TextField<>("hiddenCleared", Model.of(""));

    IModel<String> typeModel = new Model<>();
    Component otherContainer =
        new EnclosureContainer("otherContainer")
            .condition(Condition.predicate(typeModel, TYPE_OTHER::equals))
            .add(
                new TextField<>("other", Model.of(""))
                    .setLabel(Model.of("Précisez"))
                    .setRequired(true))
            .setOutputMarkupPlaceholderTag(true);

    add(
        new Form<Void>("form")
            .add(
                disabled
                    .setLabel(Model.of("Champ à désactiver"))
                    .setRequired(true)
                    .setOutputMarkupId(true),
                new AjaxLink<Void>("toggleDisabled") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  public void onClick(AjaxRequestTarget target) {
                    disabled.setEnabled(!disabled.isEnabled());
                    target.add(disabled);
                  }
                },
                hidden
                    .setLabel(Model.of("Champ à cacher"))
                    .setRequired(true)
                    .setOutputMarkupPlaceholderTag(true),
                new AjaxLink<Void>("toggleHidden") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  public void onClick(AjaxRequestTarget target) {
                    hidden.setVisible(!hidden.isVisible());
                    target.add(hidden);
                  }
                },
                hiddenCleared
                    .setLabel(Model.of("Champ à cacher, avec clear"))
                    .setRequired(true)
                    .setOutputMarkupPlaceholderTag(true),
                new AjaxLink<Void>("toggleHiddenCleared") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  public void onClick(AjaxRequestTarget target) {
                    hiddenCleared.setVisible(!hiddenCleared.isVisible());
                    FormInvalidFieldBehavior.clear(hiddenCleared);
                    target.add(hiddenCleared);
                  }
                },
                new DropDownChoice<>("type", typeModel, TYPES)
                    .setNullValid(true)
                    .setLabel(Model.of("Type"))
                    .setRequired(true)
                    .add(
                        new UpdateOnChangeAjaxEventBehavior()
                            .onChange(AjaxListeners.refresh(otherContainer))),
                otherContainer,
                new FormErrorSubmitButton("submit"),
                new FormErrorAjaxButton("ajaxSubmit")));
  }
}
