package com.rbd.advancedsecurity.repositories;

import com.rbd.advancedsecurity.entities.ConfirmationEntity;
import com.rbd.advancedsecurity.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ConfirmationEntity providing confirmation-specific data access operations.
 *
 * @author Advanced Security Team
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface ConfirmationRepository extends JpaRepository<ConfirmationEntity, Long>, JpaSpecificationExecutor<ConfirmationEntity> {

    /**
     * Find confirmation by key
     * @param key the confirmation key
     * @return Optional containing the confirmation if found
     */
    Optional<ConfirmationEntity> findByKey(String key);

    /**
     * Find confirmation by user
     * @param user the user entity
     * @return Optional containing the confirmation if found
     */
    Optional<ConfirmationEntity> findByUser(UserEntity user);

    /**
     * Find confirmation by user ID
     * @param userId the user's unique identifier
     * @return Optional containing the confirmation if found
     */
    @Query("SELECT c FROM ConfirmationEntity c WHERE c.user.userId = :userId")
    Optional<ConfirmationEntity> findByUserUserId(@Param("userId") String userId);

    /**
     * Find confirmation by user email
     * @param email the user's email address
     * @return Optional containing the confirmation if found
     */
    @Query("SELECT c FROM ConfirmationEntity c WHERE c.user.email = :email")
    Optional<ConfirmationEntity> findByUserEmail(@Param("email") String email);

    /**
     * Find confirmation by reference ID
     * @param referenceId the unique reference identifier
     * @return Optional containing the confirmation if found
     */
    Optional<ConfirmationEntity> findByReferenceId(String referenceId);

    /**
     * Check if confirmation exists for user
     * @param user the user entity
     * @return true if confirmation exists for the user
     */
    boolean existsByUser(UserEntity user);

    /**
     * Check if confirmation exists by key
     * @param key the confirmation key
     * @return true if confirmation exists with this key
     */
    boolean existsByKey(String key);

    /**
     * Delete confirmation by user
     * @param user the user entity
     * @return number of deleted records
     */
    int deleteByUser(UserEntity user);

    /**
     * Delete confirmation by key
     * @param key the confirmation key
     * @return number of deleted records
     */
    int deleteByKey(String key);

    /**
     * Delete confirmation by user ID
     * @param userId the user's unique identifier
     * @return number of deleted records
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM ConfirmationEntity c WHERE c.user.userId = :userId")
    int deleteByUserUserId(@Param("userId") String userId);

    /**
     * Find expired confirmations (older than specified date)
     * @param cutoffDate the cutoff date for expiration
     * @return List of expired confirmations
     */
    List<ConfirmationEntity> findByCreatedAtBefore(LocalDateTime cutoffDate);

    /**
     * Delete expired confirmations
     * @param cutoffDate the cutoff date for expiration
     * @return number of deleted records
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM ConfirmationEntity c WHERE c.createdAt < :cutoffDate")
    int deleteExpiredConfirmations(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find confirmations created within a specific time range
     * @param startDate start of the time range
     * @param endDate end of the time range
     * @return List of confirmations created within the range
     */
    List<ConfirmationEntity> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count total confirmations
     * @return total number of confirmations
     */
    @Query("SELECT COUNT(c) FROM ConfirmationEntity c")
    long countTotalConfirmations();

    /**
     * Count confirmations by user status
     * @param enabled the user's enabled status
     * @return number of confirmations for users with the specified status
     */
    @Query("SELECT COUNT(c) FROM ConfirmationEntity c WHERE c.user.enabled = :enabled")
    long countByUserEnabled(@Param("enabled") boolean enabled);
    @Query("SELECT COUNT(c) FROM ConfirmationEntity c WHERE c.user.enabled = :enabled")
    ConfirmationEntity findByUser_Id(int i);
    @Query("SELECT c FROM ConfirmationEntity c WHERE c.user.id = :id")
    Optional<ConfirmationEntity> findByUser_Id(@Param("id") Long id);

    List<ConfirmationEntity> key(String key);
}