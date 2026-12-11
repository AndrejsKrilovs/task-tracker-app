package krilovs.andrejs.app.entity;

public enum UserRole {
  PRODUCT_OWNER,
  BUSINESS_ANALYST,
  SCRUM_MASTER,
  SOFTWARE_DEVELOPER,
  QA_SPECIALIST;

  public boolean canManageUsers() {
    return this == PRODUCT_OWNER || this == BUSINESS_ANALYST || this == SCRUM_MASTER;
  }

  public boolean canCreateTasks() {
    return this == PRODUCT_OWNER || this == BUSINESS_ANALYST || this == SCRUM_MASTER;
  }

  public boolean canDeleteUsers() {
    return this == PRODUCT_OWNER;
  }
}
