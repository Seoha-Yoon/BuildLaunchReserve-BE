package com.buildlaunchservice.BuildLaunchReserve.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.MypageReservationsResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveReserveStatusResDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MypageInfoResDto {

	private List<MypageReservationsResDto> monthlyReservation;

	private List<MypageReservationsResDto> scheduledReservation;

}
