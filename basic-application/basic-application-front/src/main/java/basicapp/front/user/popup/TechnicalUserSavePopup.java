package basicapp.front.user.popup;

import basicapp.back.business.user.model.User;
import basicapp.back.business.user.model.atomic.UserType;
import basicapp.back.business.user.predicate.UserPredicates;
import basicapp.back.business.user.service.controller.IUserControllerService;
import basicapp.back.security.service.controller.ISecurityManagementControllerService;
import basicapp.back.util.binding.Bindings;
import basicapp.front.BasicApplicationSession;
import basicapp.front.common.form.EmailAddressTextField;
import basicapp.front.common.validator.EmailAddressUnicityValidator;
import basicapp.front.common.validator.UsernamePatternValidator;
import basicapp.front.common.validator.UsernameUnicityValidator;
import basicapp.front.user.page.TechnicalUserDetailPage;
import com.google.common.base.Preconditions;
import igloo.bootstrap.modal.AbstractAjaxModalPopupPanel;
import igloo.wicket.component.CoreLabel;
import igloo.wicket.component.EnclosureContainer;
import igloo.wicket.condition.Condition;
import igloo.wicket.feedback.FeedbackUtils;
import igloo.wicket.markup.html.panel.DelegatedMarkupPanel;
import igloo.wicket.model.BindingModel;
import igloo.wicket.model.Detachables;
import java.util.Collections;
import java.util.Objects;
import org.apache.wicket.Component;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.Session;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.form.CheckBox;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.ResourceModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.validation.IValidatable;
import org.apache.wicket.validation.IValidationError;
import org.apache.wicket.validation.ValidationError;
import org.iglooproject.spring.property.SpringPropertyIds;
import org.iglooproject.spring.property.service.IPropertyService;
import org.iglooproject.wicket.more.markup.html.form.FormMode;
import org.iglooproject.wicket.more.markup.html.form.LocaleDropDownChoice;
import org.iglooproject.wicket.more.markup.html.form.ModelValidatingForm;
import org.iglooproject.wicket.more.markup.html.link.BlankLink;
import org.iglooproject.wicket.more.model.GenericEntityModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TechnicalUserSavePopup extends AbstractAjaxModalPopupPanel<User> {

  private static final long serialVersionUID = 1L;

  private static final Logger LOGGER = LoggerFactory.getLogger(TechnicalUserSavePopup.class);

  protected static final UsernamePatternValidator USERNAME_PATTERN_VALIDATOR =
      new UsernamePatternValidator() {
        private static final long serialVersionUID = 1L;

        @Override
        protected IValidationError decorate(
            IValidationError error, IValidatable<String> validatable) {
          ((ValidationError) error)
              .setKeys(Collections.singletonList("common.validator.username.pattern"));
          return error;
        }
      };

  @SpringBean protected IUserControllerService userControllerService;

  @SpringBean protected ISecurityManagementControllerService securityManagementcontrollerService;

  @SpringBean protected IPropertyService propertyService;

  private final IModel<FormMode> formModeModel = Model.of();

  private ModelValidatingForm<User> form;

  public TechnicalUserSavePopup(String id) {
    super(id, new GenericEntityModel<>());
  }

  @Override
  protected Component createHeader(String wicketId) {
    return new CoreLabel(
        wicketId,
        addModeCondition()
            .then(new ResourceModel("user.add.title"))
            .otherwise(new StringResourceModel("user.edit.title", getModel())));
  }

  @Override
  protected Component createBody(String wicketId) {
    DelegatedMarkupPanel body = new DelegatedMarkupPanel(wicketId, getClass());

    form = new ModelValidatingForm<>("form", getModel());
    body.add(form);

    form.add(
        new TextField<>("firstName", BindingModel.of(getModel(), Bindings.user().firstName()))
            .setLabel(new ResourceModel("business.user.firstName"))
            .setRequired(true),
        new TextField<>("lastName", BindingModel.of(getModel(), Bindings.user().lastName()))
            .setLabel(new ResourceModel("business.user.lastName"))
            .setRequired(true),
        new TextField<>("username", BindingModel.of(getModel(), Bindings.user().username()))
            .setLabel(new ResourceModel("business.user.username"))
            .setRequired(true)
            .add(USERNAME_PATTERN_VALIDATOR)
            .add(new UsernameUnicityValidator(getModel())),
        new EmailAddressTextField(
                "emailAddress", BindingModel.of(getModel(), Bindings.user().emailAddress()))
            .setLabel(new ResourceModel("business.user.emailAddress"))
            .setRequired(true)
            .add(new EmailAddressUnicityValidator(getModel())),
        new LocaleDropDownChoice("locale", BindingModel.of(getModel(), Bindings.user().locale()))
            .setLabel(new ResourceModel("business.user.locale"))
            .setRequired(true),
        new EnclosureContainer("addContainer")
            .condition(addModeCondition())
            .add(
                new CheckBox("enabled", BindingModel.of(getModel(), Bindings.user().enabled()))
                    .setLabel(new ResourceModel("business.user.enabled"))
                    .setOutputMarkupId(true)));

    return body;
  }

  @Override
  protected Component createFooter(String wicketId) {
    DelegatedMarkupPanel footer = new DelegatedMarkupPanel(wicketId, TechnicalUserSavePopup.class);

    footer.add(
        new AjaxButton("save", form) {
          private static final long serialVersionUID = 1L;

          @Override
          protected void onSubmit(AjaxRequestTarget target) {
            try {
              IModel<User> userModel = TechnicalUserSavePopup.this.getModel();
              User user = userModel.getObject();
              User authenticatedUser = BasicApplicationSession.get().getUser();

              userControllerService.saveUserAdmin(user);

              Session.get().success(getString("common.success"));

              if (addModeCondition().applies()) {
                Session.get().success(getString("user.add.success.notification"));
                throw TechnicalUserDetailPage.MAPPER
                    .ignoreParameter2()
                    .map(userModel)
                    .newRestartResponseException();
              } else {
                if (authenticatedUser != null
                    && authenticatedUser.equals(user)
                    && user.getLocale() != null) {
                  BasicApplicationSession.get().setLocale(user.getLocale());
                }
                closePopup(target);
                target.add(getPage());
              }
            } catch (RestartResponseException e) { // NOSONAR
              throw e;
            } catch (Exception e) {
              if (addModeCondition().applies()) {
                LOGGER.error("Error occured while creating user", e);
              } else {
                LOGGER.error("Error occured while updating user", e);
              }
              Session.get().error(getString("common.error.unexpected"));
            }
            FeedbackUtils.refreshFeedback(target, getPage());
          }

          @Override
          protected void onError(AjaxRequestTarget target) {
            FeedbackUtils.refreshFeedback(target, getPage());
          }
        });

    BlankLink cancel = new BlankLink("cancel");
    addCancelBehavior(cancel);
    footer.add(cancel);

    return footer;
  }

  public void setUpAdd(User user) {
    Objects.requireNonNull(user);
    Preconditions.checkArgument(user.isNew());

    formModeModel.setObject(FormMode.ADD);

    user.setType(UserType.TECHNICAL);
    if (user.getLocale() == null) {
      user.setLocale(propertyService.get(SpringPropertyIds.DEFAULT_LOCALE));
    }

    getModel().setObject(user);
  }

  public void setUpEdit(User user) {
    Objects.requireNonNull(user);
    Preconditions.checkArgument(!user.isNew());
    Preconditions.checkArgument(UserPredicates.technical().apply(user));

    formModeModel.setObject(FormMode.EDIT);

    if (user.getLocale() == null) {
      user.setLocale(propertyService.get(SpringPropertyIds.DEFAULT_LOCALE));
    }

    getModel().setObject(user);
  }

  private Condition addModeCondition() {
    return FormMode.ADD.condition(formModeModel);
  }

  @Override
  protected void onDetach() {
    super.onDetach();
    Detachables.detach(formModeModel);
  }
}
