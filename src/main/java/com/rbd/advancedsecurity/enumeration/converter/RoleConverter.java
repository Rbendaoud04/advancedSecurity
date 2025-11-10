package com.rbd.advancedsecurity.enumeration.converter;

import com.rbd.advancedsecurity.enumeration.Authority;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.stream.Stream;
@Converter(autoApply = true)
public class RoleConverter implements AttributeConverter<Authority,String> {
    @Override
    public String convertToDatabaseColumn(Authority attribute) {
        if(attribute == null)return "";
        return attribute.getValue();
    }

    @Override
    public Authority convertToEntityAttribute(String dbData) {
        if(dbData == null)return null;
        return Stream.of(Authority.values())
                .filter(authority -> authority.getValue().equals(dbData))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
