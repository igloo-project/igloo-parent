package org.iglooproject.test.business.person.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class PersonSubTypeA extends Person {

  private static final long serialVersionUID = 1L;

  @Column private String specificData;

  public PersonSubTypeA() {
    super();
  }

  public PersonSubTypeA(String firstName, String lastName, String specificData) {
    super(firstName, lastName);
    this.specificData = specificData;
  }

  public String getSpecificData() {
    return specificData;
  }

  public void setSpecificData(String specificData) {
    this.specificData = specificData;
  }
}
