package org.iglooproject.spring.property.event;

import org.iglooproject.spring.property.service.IPropertyRegistry;
import org.springframework.context.ApplicationEvent;

public class PropertyRegistryInitEvent extends ApplicationEvent {

  private static final long serialVersionUID = 1L;

  public PropertyRegistryInitEvent(IPropertyRegistry propertyService) {
    super(propertyService);
  }

  @Override
  public IPropertyRegistry getSource() {
    return (IPropertyRegistry) source;
  }
}
