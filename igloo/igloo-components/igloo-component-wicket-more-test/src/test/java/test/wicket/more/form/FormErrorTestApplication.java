package test.wicket.more.form;

import static org.mockito.Mockito.mock;

import de.agilecoders.wicket.webjars.WicketWebjars;
import igloo.bootstrap.BootstrapSettings;
import igloo.bootstrap.BootstrapVersion;
import igloo.bootstrap.IBootstrapApplication;
import igloo.bootstrap5.application.WicketBootstrap5Module;
import java.util.Locale;
import org.apache.wicket.Component;
import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.resource.loader.IStringResourceLoader;
import org.apache.wicket.spring.injection.annot.SpringComponentInjector;
import org.apache.wicket.spring.test.ApplicationContextMock;
import org.iglooproject.spring.property.service.IPropertyService;

class FormErrorTestApplication extends MockApplication implements IBootstrapApplication {

  private final FormErrorPattern pattern;

  FormErrorTestApplication(FormErrorPattern pattern) {
    this.pattern = pattern;
  }

  @Override
  protected void init() {
    super.init();
    WicketWebjars.install(this);
    ApplicationContextMock applicationContext = new ApplicationContextMock();
    applicationContext.putBean(mock(IPropertyService.class));
    getComponentInstantiationListeners().add(new SpringComponentInjector(this, applicationContext));
    getResourceSettings().setThrowExceptionOnMissingResource(false);
    getResourceSettings().getStringResourceLoaders().addFirst(new DatePatternResourceLoader());
    pattern.init(this);
  }

  @Override
  public BootstrapSettings getBootstrapSettings() {
    return new BootstrapSettings(BootstrapVersion.BOOTSTRAP_5, null, new WicketBootstrap5Module());
  }

  private static class DatePatternResourceLoader implements IStringResourceLoader {

    @Override
    public String loadStringResource(
        Class<?> clazz, String key, Locale locale, String style, String variation) {
      return "datetime.pattern.date".equals(key) ? "dd/MM/yyyy" : null;
    }

    @Override
    public String loadStringResource(
        Component component, String key, Locale locale, String style, String variation) {
      return loadStringResource(component.getClass(), key, locale, style, variation);
    }
  }
}
