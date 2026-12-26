package com.nexora.entity;

import jakarta.persistence.*;

@Entity
@Table(
  name = "customers",
  uniqueConstraints = @UniqueConstraint(columnNames = "email")
)
public class Customer extends BaseEntity {

  @Column(nullable = false)
  private String fullName;

  @Column(nullable = false, unique = true)
  private String email;

  private String phone;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", unique = true)
  private AppUser user;

  protected Customer() {}

  public Customer(String n, String e, String p, AppUser u) {
    fullName = n;
    email = e.toLowerCase(java.util.Locale.ROOT);
    phone = p;
    user = u;
  }

  public String getFullName() {
    return fullName;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public AppUser getUser() {
    return user;
  }

  public void update(String n, String p) {
    fullName = n;
    phone = p;
  }
}
