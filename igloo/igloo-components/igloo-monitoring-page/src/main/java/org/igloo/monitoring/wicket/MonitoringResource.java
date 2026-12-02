package org.igloo.monitoring.wicket;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.request.http.WebResponse;
import org.apache.wicket.request.resource.IResource;
import org.igloo.monitoring.service.HealthLookup;
import org.igloo.monitoring.service.HealthStatusRenderer;

public abstract class MonitoringResource implements IResource {

  private static final long serialVersionUID = -1840613019641814018L;

  private static final String MIMETYPE_TEXT = "text/plain";
  private static final String HEADER_X_STATUS = "X-Status";

  protected MonitoringResource() {
    super();
  }

  public abstract HealthLookup getHealthLookup();

  @Override
  public void respond(Attributes attributes) {
    HealthLookup healthLookup = getHealthLookup();
    WebResponse response = (WebResponse) RequestCycle.get().getResponse();
    Charset charset = StandardCharsets.UTF_8;
    response.addHeader("Content-Type", MIMETYPE_TEXT + "; charset=" + charset.displayName());
    response.addHeader("Cache-Control", "no-cache");
    String status =
        switch (healthLookup.getStatus()) {
          case OK -> "0";
          case WARNING -> "1";
          case CRITICAL -> "2";
          case UNKNOWN -> "3";
        };
    response.addHeader(HEADER_X_STATUS, status);
    response.setStatus(200);
    response.write(new HealthStatusRenderer(healthLookup).getLookupString().getBytes(charset));
  }
}
