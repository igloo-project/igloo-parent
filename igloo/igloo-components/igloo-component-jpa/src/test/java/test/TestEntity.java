package test;

import org.iglooproject.jpa.business.generic.model.GenericEntity;

public class TestEntity extends GenericEntity<Long, TestEntity> {

  private static final long serialVersionUID = 1L;

  public TestEntity() {}

  private Long id;

  @Override
  public Long getId() {
    return id;
  }

  @Override
  public void setId(Long id) {
    this.id = id;
  }
}
