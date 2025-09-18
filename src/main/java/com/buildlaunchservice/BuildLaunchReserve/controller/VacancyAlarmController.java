package com.buildlaunchservice.BuildLaunchReserve.controller;

import static com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode.*;

import java.time.DayOfWeek;
import java.util.List;
import com.buildlaunchservice.BuildLaunchReserve.constant.SuccessResponseStatus;
import com.buildlaunchservice.BuildLaunchReserve.model.MypageInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.ResponseDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveVacancyAlarmResDto;
import org.apache.tomcat.util.http.HeaderUtil;
import org.springframework.boot.actuate.autoconfigure.observation.ObservationProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateVacancyAlarmReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.CreateVacancyAlarmResDto;
import com.buildlaunchservice.BuildLaunchReserve.service.VacancyAlarmService;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/vacancy-alarm")
@RequiredArgsConstructor
@Tag(name = "빈자리 알림 관련", description = "빈자리 알림 관련 API")
public class VacancyAlarmController {

	private final VacancyAlarmService vacancyAlarmService;

	@Operation(summary = "빈자리 알림 대상의 알림 등록 현황 조회", description = "빈자리 알림 대상에 대한 유져의 알림 등록 현황을 조회합니다.")
	@GetMapping("/{thingId}")
	public ResponseEntity retrieveVacancyAlarm(@PathVariable Long thingId){
		return ResponseUtil.createSuccessResponse();
	}

	@Operation(summary = "빈자리 알림 등록", description = "빈자리 알림을 등록합니다.")
	@PostMapping()
	public ResponseEntity createVacancyAlarm(HttpServletRequest request, @RequestBody @Valid CreateVacancyAlarmReqDto requestBody) {

		if(requestBody.getDays().isEmpty()) throw new RestApiException(VACANCY_ALARM_DAYS_NOT_EXIST);

		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		Long vacancyAlarmGroupId = vacancyAlarmService.createVacancyAlarm(memberId, requestBody.getThingId(),
			requestBody.getDays(), requestBody.getStartTime(), requestBody.getEndTime());

		CreateVacancyAlarmResDto result = CreateVacancyAlarmResDto.builder()
			.vacancyAlarmGroupId(vacancyAlarmGroupId)
			.build();

		return ResponseUtil.createSuccessResponse(result);
	}

	@Operation(summary = "빈자리 알림 등록 삭제", description = "등록된 빈자리 알림을 삭제합니다.")
	@DeleteMapping("/{vacancyAlarmGroupId}")
	public ResponseEntity deleteVacancyAlarm(HttpServletRequest request, @PathVariable Long vacancyAlarmGroupId) {

		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		vacancyAlarmService.deleteVacancyAlarm(memberId, vacancyAlarmGroupId);

		return ResponseUtil.createSuccessResponse();
	}

	@Operation(summary = "빈자리 알림 조회", description = "등록된 빈자리 알림을 조회한다.")
	@GetMapping("/alarms")
	public ResponseEntity<ResponseDto<List<RetrieveVacancyAlarmResDto>>> retrieveVacancyAlarms(HttpServletRequest request){
		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());
		List<RetrieveVacancyAlarmResDto> result = vacancyAlarmService.retrieveVacancyAlarm(memberId);
		return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS, result);
	}
}
