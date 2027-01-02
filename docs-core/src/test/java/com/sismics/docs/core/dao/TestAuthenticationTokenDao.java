package com.sismics.docs.core.dao;

import org.junit.Test;

/**
 * Test the authentication token DAO.
 */
public class TestAuthenticationTokenDao {

    /**
     * Header authentication has no auth_token cookie, so updating the last
     * connection date with a null token must be a no-op instead of running
     * a native query with a null id, which fails on PostgreSQL (#786).
     * No entity manager is set up here: the call must return before
     * touching the database.
     */
    @Test
    public void testUpdateLastConnectionDateWithNullToken() {
        new AuthenticationTokenDao().updateLastConnectionDate(null);
    }
}
