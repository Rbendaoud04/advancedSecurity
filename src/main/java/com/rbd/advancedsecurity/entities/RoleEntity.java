package com.rbd.advancedsecurity.entities;

import com.rbd.advancedsecurity.enumeration.Authority;
import com.rbd.advancedsecurity.enumeration.converter.RoleConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Setter
@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="roles")
public class RoleEntity extends BaseAuditableEntity {
    private String name;
    @Convert(converter = RoleConverter.class)
    private Authority authorities;
}
