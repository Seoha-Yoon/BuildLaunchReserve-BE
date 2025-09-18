package com.buildlaunchservice.BuildLaunchReserve.reserve;

import java.time.LocalDate;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveReserveStatusResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.service.ReserveService;

@SpringBootTest
public class RetrieveReserveTest {

	@Autowired
	ReserveService reserveService;

	@Autowired
	ReservationRepository reservationRepository;

	@Autowired
	ThingRepository thingRepository;

	@DisplayName("2023-07-01 기준으로 예약 현황 조회 service 정상작동 확인")
	@Test
	void retrieveReserveStatusTest() {
		RetrieveReserveStatusResDto result = reserveService.retrieveReserveStatus(1L,
			LocalDate.of(2023, 7, 1));

		System.out.printf(result.toString());

		Assertions.assertThat(result.getReservedDtoList().get(0).getNickname()).isEqualTo("Ray(김기윤)");
		Assertions.assertThat(result.getReservedDtoList().get(0).getStartTime()).isEqualTo("06:00:00");
	}

}
