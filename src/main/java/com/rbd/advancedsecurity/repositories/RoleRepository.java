package com.rbd.advancedsecurity.repositories;

import com.rbd.advancedsecurity.entities.RoleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for RoleEntity providing role-specific data access operations.
 *
 * @author Advanced Security Team
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long>, JpaSpecificationExecutor<RoleEntity> {

    /**
     * Find role by name
     * @param name the role name
     * @return Optional containing the role if found
     */
    Optional<RoleEntity> findByName(String name);

    /**
     * Find role by reference ID
     * @param referenceId the unique reference identifier
     * @return Optional containing the role if found
     */
    Optional<RoleEntity> findByReferenceId(String referenceId);

    /**
     * Find roles containing specific authority
     * @param authority the authority to search for
     * @return List of roles containing the authority
     */
    @Query("SELECT r FROM RoleEntity r WHERE r.authorities LIKE %:authority%")
    List<RoleEntity> findByAuthoritiesContaining(@Param("authority") String authority);

    /**
     * Find roles by name pattern (case-insensitive)
     * @param namePattern the name pattern to search for
     * @param pageable pagination parameters
     * @return Page of matching roles
     */
    @Query("SELECT r FROM RoleEntity r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :namePattern, '%'))")
    Page<RoleEntity> findByNameContainingIgnoreCase(@Param("namePattern") String namePattern, Pageable pageable);

    /**
     * Check if role exists by name
     * @param name the role name
     * @return true if role exists
     */
    boolean existsByName(String name);

    /**
     * Get all role names
     * @return List of role names
     */
    @Query("SELECT r.name FROM RoleEntity r ORDER BY r.name")
    List<String> findAllRoleNames();

    /**
     * Count users assigned to a specific role
     * @param roleName the role name
     * @return number of users with this role
     */
    @Query("SELECT COUNT(u) FROM UserEntity u WHERE u.roles.name = :roleName")
    long countUsersByRoleName(@Param("roleName") String roleName);

    Optional<RoleEntity> findByNameIgnoreCase(String name);
}