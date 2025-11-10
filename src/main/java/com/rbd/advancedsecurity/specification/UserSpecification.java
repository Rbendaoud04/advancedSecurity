package com.rbd.advancedsecurity.specification;

import com.rbd.advancedsecurity.dto.request.UserFilterDto;
import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.entities.RoleEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Specification builder for UserEntity dynamic queries
 * Provides flexible and reusable query building capabilities
 *
 * @author Advanced Security Team
 * @version 1.0
 * @since 1.0
 */
@Slf4j
@Component
public class UserSpecification {

    /**
     * Builds dynamic specification based on filter criteria
     * @param filterDto filter criteria
     * @return combined specification
     */
    public Specification<UserEntity> buildSpecification(UserFilterDto filterDto) {
        log.debug("Building specification with filters: {}", filterDto);

        return hasRoleName(filterDto.getRoleName())
                .and(hasEnabledStatus(filterDto.getEnabled()))
                .and(hasMfaStatus(filterDto.getMfa()))
                .and(hasAccountLockedStatus(filterDto.getAccountLocked()))
                .and(hasSearchTerm(filterDto.getSearchTerm()))
                .and(hasLoginDateRange(filterDto.getLoginStartDate(), filterDto.getLoginEndDate()))
                .and(hasCreationDateRange(filterDto.getCreationStartDate(), filterDto.getCreationEndDate()))
                .and(hasMinimumLoginAttempts(filterDto.getMinLoginAttempts()))
                .and(isInactive(filterDto.getInactiveDays()));
    }

    /**
     * Specification for filtering by role name
     * @param roleName role name to filter by
     * @return specification
     */
    public static Specification<UserEntity> hasRoleName(String roleName) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(roleName)) {
                return criteriaBuilder.conjunction();
            }

            Join<UserEntity, RoleEntity> roleJoin = root.join("roles", JoinType.INNER);
            return criteriaBuilder.equal(
                    criteriaBuilder.lower(roleJoin.get("name")),
                    roleName.toLowerCase()
            );
        };
    }

    /**
     * Specification for filtering by enabled status
     * @param enabled enabled status to filter by
     * @return specification
     */
    public static Specification<UserEntity> hasEnabledStatus(Boolean enabled) {
        return (root, query, criteriaBuilder) -> {
            if (enabled == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("enabled"), enabled);
        };
    }

    /**
     * Specification for filtering by MFA status
     * @param mfa MFA status to filter by
     * @return specification
     */
    public static Specification<UserEntity> hasMfaStatus(Boolean mfa) {
        return (root, query, criteriaBuilder) -> {
            if (mfa == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("mfa"), mfa);
        };
    }

    /**
     * Specification for filtering by account locked status
     * @param accountLocked account locked status to filter by
     * @return specification
     */
    public static Specification<UserEntity> hasAccountLockedStatus(Boolean accountLocked) {
        return (root, query, criteriaBuilder) -> {
            if (accountLocked == null) {
                return criteriaBuilder.conjunction();
            }
            // Note: accountNonLocked is the field name, so we negate the value
            return criteriaBuilder.equal(root.get("accountNonLocked"), !accountLocked);
        };
    }

    /**
     * Specification for searching in first name, last name, and email
     * @param searchTerm search term
     * @return specification
     */
    public static Specification<UserEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(searchTerm)) {
                return criteriaBuilder.conjunction();
            }

            String likePattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("firstName")),
                            likePattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("lastName")),
                            likePattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("email")),
                            likePattern
                    )
            );
        };
    }

    /**
     * Specification for filtering by login date range
     * @param startDate start date
     * @param endDate end date
     * @return specification
     */
    public static Specification<UserEntity> hasLoginDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("lastLogin"), startDate));
            }

            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("lastLogin"), endDate));
            }

            return predicates.isEmpty() ?
                    criteriaBuilder.conjunction() :
                    criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Specification for filtering by creation date range
     * @param startDate start date
     * @param endDate end date
     * @return specification
     */
    public static Specification<UserEntity> hasCreationDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            return predicates.isEmpty() ?
                    criteriaBuilder.conjunction() :
                    criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Specification for filtering by minimum login attempts
     * @param minAttempts minimum login attempts
     * @return specification
     */
    public static Specification<UserEntity> hasMinimumLoginAttempts(Integer minAttempts) {
        return (root, query, criteriaBuilder) -> {
            if (minAttempts == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("loginAttempts"), minAttempts);
        };
    }

    /**
     * Specification for filtering inactive users
     * @param inactiveDays number of days to consider inactive
     * @return specification
     */
    public static Specification<UserEntity> isInactive(Integer inactiveDays) {
        return (root, query, criteriaBuilder) -> {
            if (inactiveDays == null) {
                return criteriaBuilder.conjunction();
            }

            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(inactiveDays);

            return criteriaBuilder.or(
                    criteriaBuilder.isNull(root.get("lastLogin")),
                    criteriaBuilder.lessThan(root.get("lastLogin"), cutoffDate)
            );
        };
    }

    /**
     * Specification for filtering by email domain
     * @param domain email domain
     * @return specification
     */
    public static Specification<UserEntity> hasEmailDomain(String domain) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(domain)) {
                return criteriaBuilder.conjunction();
            }

            String domainPattern = "%@" + domain.toLowerCase();
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")),
                    domainPattern
            );
        };
    }

    /**
     * Specification for filtering by phone country code
     * @param countryCode phone country code
     * @return specification
     */
    public static Specification<UserEntity> hasPhoneCountryCode(String countryCode) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(countryCode)) {
                return criteriaBuilder.conjunction();
            }

            String codePattern = countryCode + "%";
            return criteriaBuilder.like(root.get("phone"), codePattern);
        };
    }

    /**
     * Specification for filtering users with QR code
     * @param hasQrCode whether user has QR code
     * @return specification
     */
    public static Specification<UserEntity> hasQrCode(Boolean hasQrCode) {
        return (root, query, criteriaBuilder) -> {
            if (hasQrCode == null) {
                return criteriaBuilder.conjunction();
            }

            if (hasQrCode) {
                return criteriaBuilder.isNotNull(root.get("qrCodeImageUri"));
            } else {
                return criteriaBuilder.isNull(root.get("qrCodeImageUri"));
            }
        };
    }

    /**
     * Specification for filtering by role authority
     * @param authority role authority
     * @return specification
     */
    public static Specification<UserEntity> hasRoleAuthority(String authority) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(authority)) {
                return criteriaBuilder.conjunction();
            }

            Join<UserEntity, RoleEntity> roleJoin = root.join("roles", JoinType.INNER);
            String authorityPattern = "%" + authority.toLowerCase() + "%";

            return criteriaBuilder.like(
                    criteriaBuilder.lower(roleJoin.get("authorities")),
                    authorityPattern
            );
        };
    }

    /**
     * Specification for filtering users created by specific user
     * @param createdBy user who created the records
     * @return specification
     */
    public static Specification<UserEntity> wasCreatedBy(String createdBy) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(createdBy)) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("createdBy")),
                    createdBy.toLowerCase()
            );
        };
    }

    /**
     * Specification for filtering users updated by specific user
     * @param updatedBy user who updated the records
     * @return specification
     */
    public static Specification<UserEntity> wasUpdatedBy(String updatedBy) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(updatedBy)) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("updatedBy")),
                    updatedBy.toLowerCase()
            );
        };
    }

    /**
     * Specification for filtering users with bio containing specific text
     * @param bioText text to search in bio
     * @return specification
     */
    public static Specification<UserEntity> hasBioContaining(String bioText) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(bioText)) {
                return criteriaBuilder.conjunction();
            }

            String bioPattern = "%" + bioText.toLowerCase() + "%";
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("bio")),
                    bioPattern
            );
        };
    }

    /**
     * Specification for filtering users with profile image
     * @param hasImage whether user has profile image
     * @return specification
     */
    public static Specification<UserEntity> hasProfileImage(Boolean hasImage) {
        return (root, query, criteriaBuilder) -> {
            if (hasImage == null) {
                return criteriaBuilder.conjunction();
            }

            if (hasImage) {
                return criteriaBuilder.and(
                        criteriaBuilder.isNotNull(root.get("imageUrl")),
                        criteriaBuilder.notEqual(root.get("imageUrl"), "")
                );
            } else {
                return criteriaBuilder.or(
                        criteriaBuilder.isNull(root.get("imageUrl")),
                        criteriaBuilder.equal(root.get("imageUrl"), "")
                );
            }
        };
    }

    /**
     * Complex specification combining multiple criteria with OR logic
     * @param filterDto filter criteria
     * @return combined specification with OR logic
     */
    public Specification<UserEntity> buildOrSpecification(UserFilterDto filterDto) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filterDto.getRoleName())) {
                Join<UserEntity, RoleEntity> roleJoin = root.join("roles", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(roleJoin.get("name")),
                        filterDto.getRoleName().toLowerCase()
                ));
            }

            if (filterDto.getEnabled() != null) {
                predicates.add(criteriaBuilder.equal(root.get("enabled"), filterDto.getEnabled()));
            }

            if (filterDto.getMfa() != null) {
                predicates.add(criteriaBuilder.equal(root.get("mfa"), filterDto.getMfa()));
            }

            if (StringUtils.hasText(filterDto.getSearchTerm())) {
                String likePattern = "%" + filterDto.getSearchTerm().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), likePattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), likePattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), likePattern)
                ));
            }

            return predicates.isEmpty() ?
                    criteriaBuilder.conjunction() :
                    criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }
}