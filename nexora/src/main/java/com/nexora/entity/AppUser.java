package com.nexora.entity;

import com.nexora.enums.RoleName;
import jakarta.persistence.*;

@Entity
@Table(
  name = "app_users",
  uniqueConstraints = @UniqueConstraint(columnNames = "email")
)
public class AppUser extends BaseEntity {

  @Column(nullable = false)
  private String fullName;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private RoleName role;

  @Column(nullable = false)
  private boolean active = true;

  protected AppUser() {}

  public AppUser(String n, String e, String p, RoleName r) {
    fullName = n;
    email = e.toLowerCase(java.util.Locale.ROOT);
    passwordHash = p;
    role = r;
  }

  public String getFullName() {
    return fullName;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public RoleName getRole() {
    return role;
  }

  public boolean isActive() {
    return active;
  }

  public void update(String n, boolean a) {
    fullName = n;
    active = a;
  }
}
