package com.rbd.advancedsecurity.repositories;

import com.rbd.advancedsecurity.entities.CredentialEntity;
import com.rbd.advancedsecurity.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for CredentialEntity providing credential-specific data access operations.
 *
 * @author Advanced Security Team
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface CredentialRepository extends JpaRepository<CredentialEntity, Long>, JpaSpecificationExecutor<CredentialEntity> {

    /**
     * Find credential by user
     * @param user the user entity
     * @return Optional containing the credential if found
     */
    Optional<CredentialEntity> findByUser(UserEntity user);

    /**
     * Find credential by user ID
     * @param userId the user's unique identifier
     * @return Optional containing the credential if found
     */
    @Query("SELECT c FROM CredentialEntity c WHERE c.user.userId = :userId")
    Optional<CredentialEntity> findByUserUserId(@Param("userId") String userId);

    /**
     * Find credential by user email
     * @param email the user's email address
     * @return Optional containing the credential if found
     */
    @Query("SELECT c FROM CredentialEntity c WHERE c.user.email = :email")
    Optional<CredentialEntity> findByUserEmail(@Param("email") String email);

    /**
     * Find credential by reference ID
     * @param referenceId the unique reference identifier
     * @return Optional containing the credential if found
     */
    Optional<CredentialEntity> findByReferenceId(String referenceId);

    /**
     * Check if credential exists for user
     * @param user the user entity
     * @return true if credential exists for the user
     */
    boolean existsByUser(UserEntity user);

    /**
     * Check if credential exists for user ID
     * @param userId the user's unique identifier
     * @return true if credential exists for the user ID
     */
    @Query("SELECT COUNT(c) > 0 FROM CredentialEntity c WHERE c.user.userId = :userId")
    boolean existsByUserUserId(@Param("userId") String userId);

    /**
     * Update password for a user
     * @param userId the user's unique identifier
     * @param newPassword the new password hash
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE CredentialEntity c SET c.password = :newPassword, c.updatedAt = :updatedAt WHERE c.user.userId = :userId")
    int updatePasswordByUserId(@Param("userId") String userId, @Param("newPassword") String newPassword, @Param("updatedAt") LocalDateTime updatedAt);

    /**
     * Delete credential by user
     * @param user the user entity
     * @return number of deleted records
     */
    int deleteByUser(UserEntity user);

    /**
     * Delete credential by user ID
     * @param userId the user's unique identifier
     * @return number of deleted records
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM CredentialEntity c WHERE c.user.userId = :userId")
    int deleteByUserUserId(@Param("userId") String userId);

    /**
     * Find credentials updated within a specific time range
     * @param startDate start of the time range
     * @param endDate end of the time range
     * @return List of credentials updated within the range
     */
    List<CredentialEntity> findByUpdatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count total credentials
     * @return total number of credentials
     */
    @Query("SELECT COUNT(c) FROM CredentialEntity c")
    long countTotalCredentials();
}