package basicapp.front.console.common.component;

import org.apache.wicket.markup.html.panel.Panel;

public class ConsoleHeaderEnvironmentPanel extends Panel {

  private static final long serialVersionUID = 1L;

  public ConsoleHeaderEnvironmentPanel(String id) {
    super(id);

    add(new ConsoleEnvironmentPanel("environment"));
  }
}
