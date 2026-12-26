package com.nexora.entity;

import jakarta.persistence.*;

@Entity
@Table(
  name = "categories",
  uniqueConstraints = @UniqueConstraint(columnNames = "name")
)
public class Category extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String name;

  private String description;

  protected Category() {}

  public Category(String n, String d) {
    name = n;
    description = d;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public void edit(String n, String d) {
    name = n;
    description = d;
  }
}
