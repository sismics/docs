-- Enforce username unicity in the database (issue #748): a double click on
-- user creation could insert two active users with the same username,
-- because the check in UserDao.create() and the insert are not atomic.
-- Keep the earliest active user of each duplicated username and soft-delete
-- the later duplicates, so instances already affected can still upgrade.
update T_USER set USE_DELETEDATE_D = NOW() where USE_DELETEDATE_D is null and USE_ID_C in (select USE_ID_C from (select USE_ID_C, row_number() over (partition by USE_USERNAME_C order by USE_CREATEDATE_D, USE_ID_C) as rn from T_USER where USE_DELETEDATE_D is null) dup where rn > 1);
-- Free the username of deleted users (a plain unique index is used instead of
-- a partial index because H2 does not support partial indexes). The user ID
-- suffix keeps the renamed username unique and within the 50 chars column.
update T_USER set USE_USERNAME_C = substring(USE_USERNAME_C, 1, 13) || '#' || USE_ID_C where USE_DELETEDATE_D is not null;
create unique index IDX_USE_USERNAME_C on T_USER (USE_USERNAME_C);
update T_CONFIG set CFG_VALUE_C = '32' where CFG_ID_C = 'DB_VERSION';
