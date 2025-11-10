package com.rbd.advancedsecurity.repositories;

import com.rbd.advancedsecurity.entities.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
 * Repository interface for UserEntity providing comprehensive data access operations.
 * Extends JpaRepository for basic CRUD operations and JpaSpecificationExecutor for dynamic queries.
 *
 * @author Advanced Security Team
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long>, JpaSpecificationExecutor<UserEntity> {

    // ==================== FINDER METHODS ====================

    /**
     * Find user by unique user ID
     * @param userId the unique user identifier
     * @return Optional containing the user if found
     */
    Optional<UserEntity> findByUserId(String userId);

    /**
     * Find user by email address
     * @param email the user's email address
     * @return Optional containing the user if found
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * Find user by reference ID
     * @param referenceId the unique reference identifier
     * @return Optional containing the user if found
     */
    Optional<UserEntity> findByReferenceId(String referenceId);

    /**
     * Find users by role name with pagination
     * @param roleName the role name to search for
     * @param pageable pagination parameters
     * @return Page of users with the specified role
     */
    @Query("SELECT u FROM UserEntity u WHERE u.roles.name = :roleName")
    Page<UserEntity> findByRoleName(@Param("roleName") String roleName, Pageable pageable);

    /**
     * Find all enabled users
     * @param pageable pagination parameters
     * @return Page of enabled users
     */
    Page<UserEntity> findByEnabledTrue(Pageable pageable);

    /**
     * Find all disabled users
     * @param pageable pagination parameters
     * @return Page of disabled users
     */
    Page<UserEntity> findByEnabledFalse(Pageable pageable);

    /**
     * Find users with MFA enabled
     * @param pageable pagination parameters
     * @return Page of users with MFA enabled
     */
    Page<UserEntity> findByMfaTrue(Pageable pageable);

    /**
     * Find locked user accounts
     * @param pageable pagination parameters
     * @return Page of locked user accounts
     */
    Page<UserEntity> findByAccountNonLockedFalse(Pageable pageable);

    /**
     * Find users with failed login attempts greater than specified threshold
     * @param attempts minimum number of failed attempts
     * @param pageable pagination parameters
     * @return Page of users with excessive failed login attempts
     */
    Page<UserEntity> findByLoginAttemptsGreaterThan(Integer attempts, Pageable pageable);

    /**
     * Find users who logged in within a specific time range
     * @param startDate start of the time range
     * @param endDate end of the time range
     * @param pageable pagination parameters
     * @return Page of users who logged in within the specified range
     */
    Page<UserEntity> findByLastLoginBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Search users by first name or last name (case-insensitive)
     * @param firstName first name to search for
     * @param lastName last name to search for
     * @param pageable pagination parameters
     * @return Page of matching users
     */
    @Query("SELECT u FROM UserEntity u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :firstName, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))")
    Page<UserEntity> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            Pageable pageable);

    // ==================== EXISTENCE CHECKS ====================

    /**
     * Check if user exists by email
     * @param email the email to check
     * @return true if user exists with this email
     */
    boolean existsByEmail(String email);

    /**
     * Check if user exists by user ID
     * @param userId the user ID to check
     * @return true if user exists with this user ID
     */
    boolean existsByUserId(String userId);

    /**
     * Check if user exists by phone number
     * @param phone the phone number to check
     * @return true if user exists with this phone number
     */
    boolean existsByPhone(String phone);

    // ==================== COUNT METHODS ====================

    /**
     * Count users by enabled status
     * @param enabled the enabled status
     * @return number of users with the specified enabled status
     */
    long countByEnabled(boolean enabled);

    /**
     * Count users with MFA enabled
     * @return number of users with MFA enabled
     */
    long countByMfaTrue();

    /**
     * Count users by role name
     * @param roleName the role name
     * @return number of users with the specified role
     */
    @Query("SELECT COUNT(u) FROM UserEntity u WHERE u.roles.name = :roleName")
    long countByRoleName(@Param("roleName") String roleName);

    // ==================== UPDATE METHODS ====================

    /**
     * Update user's last login timestamp
     * @param userId the user ID
     * @param lastLogin the last login timestamp
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.lastLogin = :lastLogin WHERE u.userId = :userId")
    int updateLastLogin(@Param("userId") String userId, @Param("lastLogin") LocalDateTime lastLogin);

    /**
     * Update user's login attempts count
     * @param userId the user ID
     * @param attempts the number of login attempts
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.loginAttempts = :attempts WHERE u.userId = :userId")
    int updateLoginAttempts(@Param("userId") String userId, @Param("attempts") Integer attempts);

    /**
     * Lock user account
     * @param userId the user ID
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.accountNonLocked = false WHERE u.userId = :userId")
    int lockUserAccount(@Param("userId") String userId);

    /**
     * Unlock user account
     * @param userId the user ID
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.accountNonLocked = true, u.loginAttempts = 0 WHERE u.userId = :userId")
    int unlockUserAccount(@Param("userId") String userId);

    /**
     * Enable or disable user account
     * @param userId the user ID
     * @param enabled the enabled status
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.enabled = :enabled WHERE u.userId = :userId")
    int updateUserEnabledStatus(@Param("userId") String userId, @Param("enabled") boolean enabled);

    /**
     * Update user's MFA status
     * @param userId the user ID
     * @param mfaEnabled the MFA enabled status
     * @return number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserEntity u SET u.mfa = :mfaEnabled WHERE u.userId = :userId")
    int updateMfaStatus(@Param("userId") String userId, @Param("mfaEnabled") boolean mfaEnabled);

    // ==================== CUSTOM QUERIES ====================

    /**
     * Find users who haven't logged in for a specified number of days
     * @param cutoffDate days number of days
     * @param pageable pagination parameters
     * @return Page of inactive users
     */
    @Query("SELECT u FROM UserEntity u WHERE u.lastLogin IS NULL OR u.lastLogin < :cutoffDate")
    Page<UserEntity> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate, Pageable pageable);

    /**
     * Find users with specific authorities through their roles
     * @param authority the authority to search for
     * @param pageable pagination parameters
     * @return Page of users with the specified authority
     */
    @Query("SELECT u FROM UserEntity u WHERE u.roles.authorities LIKE %:authority%")
    Page<UserEntity> findByAuthority(@Param("authority") String authority, Pageable pageable);

    /**
     * Get user statistics grouped by role
     * @return List of role statistics
     */
    @Query("SELECT u.roles.name as roleName, COUNT(u) as userCount FROM UserEntity u GROUP BY u.roles.name")
    List<Object[]> getUserStatisticsByRole();

    /**
     * Find users created within a date range
     * @param startDate start date
     * @param endDate end date
     * @param pageable pagination parameters
     * @return Page of users created within the specified range
     */
    Page<UserEntity> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}