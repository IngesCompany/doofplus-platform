package com.ingescompany.doofplus.platform.iam.infrastructure.persistence.jpa.repositories;

import com.ingescompany.doofplus.platform.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Spring Data repository for IAM user persistence entities.
 */
@Repository
public interface UserPersistenceRepository extends JpaRepository<UserPersistenceEntity, Long>
{
    /**
     * This method is responsible for finding the user by username.
     * @param username The username.
     * @return The user object.
     */
    Optional<UserPersistenceEntity> findByEmail(String email);

    /**
     * This method is responsible for checking if the user exists by username.
     * @param username The username.
     * @return True if the user exists, false otherwise.
     */
    boolean existsByEmail(String email);

    boolean existsByOrganizationId(Long organizationId);

    long countByOrganizationId(Long organizationId);

    /**
     * Updates only the failed sign-in attempts and the lock of a user.
     *
     * @param id                   the id of the user
     * @param failedSignInAttempts the failed attempts in a row
     * @param lockedUntil          the end of the lock, or null
     */
    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update UserPersistenceEntity u set u.failedSignInAttempts = :attempts, u.lockedUntil = :lockedUntil where u.id = :id")
    void updateSignInState(@Param("id") Long id, @Param("attempts") int failedSignInAttempts,
                           @Param("lockedUntil") LocalDateTime lockedUntil);

}

