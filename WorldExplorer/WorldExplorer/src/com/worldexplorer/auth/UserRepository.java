package com.worldexplorer.auth;

import java.util.Optional;

/** Account storage used by authentication. */
public interface UserRepository {
    Optional<String> findPasswordHash(String username);

    boolean create(String username, String passwordHash);
}
