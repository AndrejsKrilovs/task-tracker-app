package krilovs.andrejs.app.repository;

import krilovs.andrejs.app.entity.UserRole;

/** Данные пользователя, нужные для проверки токена; role может быть null, пока роль не выдана. */
public record UserAccount(UserRole role) {
}
