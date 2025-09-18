package com.buildlaunchservice.BuildLaunchReserve.util;

import java.time.LocalDate;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DateTimeUtil {

	public LocalDate getStartDateOfMonth(LocalDate now){
		return now.withDayOfMonth(1);
	}
	public LocalDate getEndDateOfMonth(LocalDate now){
		return now.withDayOfMonth(now.lengthOfMonth());
	}

}
