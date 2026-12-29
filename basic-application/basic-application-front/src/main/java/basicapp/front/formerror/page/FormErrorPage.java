package basicapp.front.formerror.page;

import static org.iglooproject.jpa.security.business.authority.util.CoreAuthorityConstants.ROLE_ADMIN;

import basicapp.front.common.template.MainTemplate;
import basicapp.front.formerror.component.FormErrorAjaxPanel;
import basicapp.front.formerror.component.FormErrorFieldsPanel;
import basicapp.front.formerror.component.FormErrorNestedFormsPanel;
import basicapp.front.formerror.component.FormErrorPageRefreshPanel;
import basicapp.front.formerror.component.FormErrorPopupsPanel;
import basicapp.front.formerror.component.FormErrorReminderPanel;
import basicapp.front.formerror.component.FormErrorRepeatersPanel;
import basicapp.front.formerror.component.FormErrorStatePanel;
import igloo.wicket.component.CoreLabel;
import igloo.wicket.condition.Condition;
import org.apache.wicket.authroles.authorization.strategies.role.annotations.AuthorizeInstantiation;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.iglooproject.wicket.more.link.descriptor.IPageLinkDescriptor;
import org.iglooproject.wicket.more.link.descriptor.builder.LinkDescriptorBuilder;
import org.iglooproject.wicket.more.markup.html.template.model.BreadCrumbElement;

@AuthorizeInstantiation(ROLE_ADMIN)
public class FormErrorPage extends MainTemplate {

  private static final long serialVersionUID = 1L;

  public static IPageLinkDescriptor linkDescriptor() {
    return LinkDescriptorBuilder.start()
        .validator(Condition.role(ROLE_ADMIN))
        .page(FormErrorPage.class);
  }

  public FormErrorPage(PageParameters parameters) {
    super(parameters);

    addBreadCrumbElement(
        new BreadCrumbElement(Model.of("Erreurs de formulaire"), FormErrorPage.linkDescriptor()));

    add(
        new CoreLabel("title", Model.of("Erreurs de formulaire")),
        FormErrorPage.linkDescriptor().link("reset"),
        new FormErrorFieldsPanel("fields"),
        new FormErrorReminderPanel("reminder"),
        new FormErrorStatePanel("state"),
        new FormErrorPageRefreshPanel("pageRefresh"),
        new FormErrorNestedFormsPanel("nestedForms"),
        new FormErrorPopupsPanel("popups"),
        new FormErrorAjaxPanel("ajax"),
        new FormErrorRepeatersPanel("repeaters"));
  }

  @Override
  protected Class<? extends WebPage> getFirstMenuPage() {
    return FormErrorPage.class;
  }
}
