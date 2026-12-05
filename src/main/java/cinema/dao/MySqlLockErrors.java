package cinema.dao;

import java.sql.SQLException;

public final class MySqlLockErrors {
    private static final int MYSQL_LOCK_WAIT_TIMEOUT = 1205;
    private static final int MYSQL_LOCK_DEADLOCK = 1213;

    private MySqlLockErrors() {
    }

    public static boolean isLockConflict(Throwable failure) {
        // Hibernate can wrap both errors, so check the MySQL code in the cause chain.
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && (sqlException.getErrorCode() == MYSQL_LOCK_WAIT_TIMEOUT
                    || sqlException.getErrorCode() == MYSQL_LOCK_DEADLOCK)) {
                return true;
            }
        }
        return false;
    }
}
