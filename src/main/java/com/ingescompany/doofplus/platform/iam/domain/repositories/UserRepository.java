package com.ingescompany.doofplus.platform.iam.domain.repositories;

import com.ingescompany.doofplus.platform.iam.domain.model.aggregates.User;

import java.util.List;
import java.util.Optional;

/**
 * IAM user repository port.
 */
public interface UserRepository {
    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    User save(User user);

    /**
     * Saves only the failed sign-in attempts and the lock of an existing user.
     *
     * @param user the user with its sign-in state
     */
    void saveSignInState(User user);

    boolean existsByEmail(String email);

    boolean existsByOrganizationId(Long organizationId);

    long countByOrganizationId(Long organizationId);
}

