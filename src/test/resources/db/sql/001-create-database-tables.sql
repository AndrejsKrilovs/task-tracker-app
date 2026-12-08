CREATE SCHEMA IF NOT EXISTS test;

CREATE TABLE IF NOT EXISTS test.user_table (
  ut_username     VARCHAR(30) PRIMARY KEY,
  ut_password     VARCHAR(100) NOT NULL,
  ut_email        VARCHAR(35),
  ut_role         VARCHAR(25),
  ut_registered   TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ut_last_visit   TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE IF NOT EXISTS test.task_table (
  tt_id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  tt_title         VARCHAR(50) NOT NULL,
  tt_description   TEXT,
  tt_status        VARCHAR(30) NOT NULL,
  tt_created       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
  tt_modified      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
  tt_user_id       VARCHAR(30),
  tt_assigned_to   VARCHAR(30),
  tt_version       BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT fk_user        FOREIGN KEY (tt_user_id)     REFERENCES test.user_table(ut_username) ON DELETE SET NULL,
  CONSTRAINT fk_assignet_to FOREIGN KEY (tt_assigned_to) REFERENCES test.user_table(ut_username) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS test.user_profile_table (
  up_username      VARCHAR(30) PRIMARY KEY,
  up_name          VARCHAR(20) NOT NULL,
  up_surname       VARCHAR(20) NOT NULL,
  CONSTRAINT fk_user_profile FOREIGN KEY (up_username) REFERENCES test.user_table(ut_username)
);
