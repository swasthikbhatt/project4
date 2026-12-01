package com.example.project4.convertor;

import com.example.project4.enums.Gender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class GenderConvertor implements AttributeConverter<Gender, Character>
{
    /**
     * Converts the Gender enum to a single-character code for database storage.
     * @param gender  the entity attribute value to be converted
     * @return the corresponding single-character code for the database column
     */
    @Override
    public Character convertToDatabaseColumn(Gender gender)
    {
        if (gender == null) return null;
        return switch (gender)
        {
            case MALE -> 'M';
            case FEMALE -> 'F';
            case OTHER -> 'O';
        };
    }

    /**
     * Converts a single-character code from the database back to the Gender enum.
     * @param code  the database column value to be converted
     * @return the corresponding Gender enum value
     */
    @Override
    public Gender convertToEntityAttribute(Character code)
    {
        if (code == null) return null;
        return switch (code)
        {
            case 'M' -> Gender.MALE;
            case 'F' -> Gender.FEMALE;
            case 'O' -> Gender.OTHER;
            default -> throw new IllegalArgumentException("Unknown gender code: " + code);
        };
    }
}