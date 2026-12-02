package igloo.wicket.markup.html.panel;

import org.apache.wicket.markup.html.panel.Panel;

public final class InvisiblePanel extends Panel {

  private static final long serialVersionUID = 1L;

  public InvisiblePanel(String id) {
    super(id);

    setVisible(false);
  }
}
