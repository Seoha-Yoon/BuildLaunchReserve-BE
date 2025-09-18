package com.buildlaunchservice.BuildLaunchReserve.enums.converter;

import java.time.DayOfWeek;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DayOfWeekConverter implements AttributeConverter<DayOfWeek, Integer> {

	@Override
	public Integer convertToDatabaseColumn(DayOfWeek dayOfWeek) {
		int result = dayOfWeek.getValue();
		return result == 7 ? 0 : result;

	}

	@Override
	public DayOfWeek convertToEntityAttribute(Integer integer) {
		return DayOfWeek.of(integer == 0 ? 7 : integer);
	}
}
