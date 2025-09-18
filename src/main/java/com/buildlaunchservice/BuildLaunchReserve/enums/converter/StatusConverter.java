package com.buildlaunchservice.BuildLaunchReserve.enums.converter;

import com.buildlaunchservice.BuildLaunchReserve.enums.Status;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusConverter implements AttributeConverter<Status, String> {

	@Override
	public String convertToDatabaseColumn(Status status) {
		return status.getCode();
	}

	@Override
	public Status convertToEntityAttribute(String code) {
		return Status.getEnum(code);
	}

}
