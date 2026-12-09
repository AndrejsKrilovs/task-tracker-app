package krilovs.andrejs.app.entity;

public enum UserRole {
  PRODUCT_OWNER,
  BUSINESS_ANALYST,
  SCRUM_MASTER,
  SOFTWARE_DEVELOPER,
  QA_SPECIALIST;

  /** Видит и редактирует всех пользователей; остальные - только себя. */
  public boolean canManageUsers() {
    return this == PRODUCT_OWNER || this == BUSINESS_ANALYST || this == SCRUM_MASTER;
  }

  /** Создают задачи; остальные роли только работают с ними. */
  public boolean canCreateTasks() {
    return this == PRODUCT_OWNER || this == BUSINESS_ANALYST || this == SCRUM_MASTER;
  }
}
