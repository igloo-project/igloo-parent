package basicapp.front.common.template.theme.advanced;

import basicapp.front.BasicApplicationApplication;
import org.apache.wicket.markup.html.panel.Panel;

public class SidebarNavbarPanel extends Panel {

  private static final long serialVersionUID = 1L;

  public SidebarNavbarPanel(String id) {
    super(id);

    add(BasicApplicationApplication.get().getHomePageLinkDescriptor().link("home"));
  }
}
