package test.wicket.more.form;

import igloo.wicket.behavior.FormInvalidFieldBehavior;
import org.apache.wicket.markup.html.form.Check;
import org.apache.wicket.markup.html.form.CheckGroup;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.markup.html.form.Radio;
import org.apache.wicket.markup.html.form.RadioGroup;
import org.apache.wicket.protocol.http.WebApplication;
import org.iglooproject.wicket.more.util.listener.FormInvalidDecoratorListener;

enum FormErrorPattern {
  FORM_INVALID_DECORATOR_LISTENER {
    @Override
    void init(WebApplication application) {
      FormInvalidDecoratorListener.init(application);
      application
          .getComponentInstantiationListeners()
          .add(component -> {
            switch (component) {
              case RadioGroup<?> _, CheckGroup<?> _ -> {}
              case FormComponent<?> _, Radio<?> _, Check<?> _ -> component.setOutputMarkupId(true);
              default -> {}
            }
          });
    }
  },
  FORM_INVALID_FIELD_BEHAVIOR {
    @Override
    void init(WebApplication application) {
      FormInvalidFieldBehavior.init(application);
    }
  };

  abstract void init(WebApplication application);
}
