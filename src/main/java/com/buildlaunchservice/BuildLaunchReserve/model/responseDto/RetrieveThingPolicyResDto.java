package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import java.text.spi.DateFormatProvider;
import java.time.format.DateTimeFormatter;

import com.buildlaunchservice.BuildLaunchReserve.entity.Policy;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RetrieveThingPolicyResDto {
	private Long thingId;
	private String availStartTime;
	private String availEndTime;
	private String availDay;
	private int availReserveDayBefore;
	private int intervalMin;

	public RetrieveThingPolicyResDto(Long thingId, Policy policy) {
		this.thingId = thingId;

		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
		this.availStartTime = policy.getAvailStartTime().format(dateTimeFormatter);
		this.availEndTime = policy.getAvailEndTime().format(dateTimeFormatter);
		this.availDay = policy.getAvailDayCode().getLabel();
		this.availReserveDayBefore = policy.getAvailReserveDayBefore();
		this.intervalMin = policy.getIntervalMin();

	}
}
