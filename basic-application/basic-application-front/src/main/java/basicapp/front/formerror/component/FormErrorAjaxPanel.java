package basicapp.front.formerror.component;

import igloo.wicket.feedback.FeedbackUtils;
import org.apache.wicket.Session;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.form.CheckBox;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;
import org.apache.wicket.validation.validator.StringValidator;
import org.iglooproject.wicket.more.common.behavior.UpdateOnChangeAjaxEventBehavior;

public class FormErrorAjaxPanel extends Panel {

  private static final long serialVersionUID = 1L;

  public FormErrorAjaxPanel(String id) {
    super(id);

    add(
        new Form<Void>("form")
            .add(
                new TextField<>("updating", Model.of(""))
                    .setLabel(Model.of("Validé au changement"))
                    .setRequired(true)
                    .add(StringValidator.minimumLength(3))
                    .add(
                        new AjaxFormComponentUpdatingBehavior("change") {
                          private static final long serialVersionUID = 1L;

                          @Override
                          protected void onUpdate(AjaxRequestTarget target) {
                            FeedbackUtils.refreshFeedback(target, getPage());
                          }

                          @Override
                          protected void onError(AjaxRequestTarget target, RuntimeException e) {
                            super.onError(target, e);
                            FeedbackUtils.refreshFeedback(target, getPage());
                          }
                        }),
                new TextField<>("updateOnChange", Model.of(""))
                    .setLabel(Model.of("Mis à jour au changement"))
                    .setRequired(true)
                    .add(StringValidator.minimumLength(3))
                    .add(new UpdateOnChangeAjaxEventBehavior()),
                new TextField<>("neighbour", Model.of(""))
                    .setLabel(Model.of("Champ voisin"))
                    .setRequired(true),
                new AjaxLink<Void>("link") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  public void onClick(AjaxRequestTarget target) {
                    Session.get().info("Action Ajax sans rapport avec le formulaire.");
                    FeedbackUtils.refreshFeedback(target, getPage());
                  }
                },
                new FormErrorAjaxButton("ajaxSubmit")),
        new CheckBox("alone", Model.of(false)).setLabel(Model.of("Champ hors form")));
  }
}
