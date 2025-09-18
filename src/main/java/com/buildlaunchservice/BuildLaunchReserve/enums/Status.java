package com.buildlaunchservice.BuildLaunchReserve.enums;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Status implements BaseCodeEnum {

	INACTIVE("INACTIVE", "비활성"),
	ACTIVE("ACTIVE", "활성");

	private final String code;
	private final String description;

	private static final Map<String, Status> CODE_MAP = Stream.of(values()).collect(Collectors.toMap(Status::getCode, e->e));

	public static Status getEnum(String code) {
		return CODE_MAP.get(code);
	}
}
