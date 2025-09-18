package com.buildlaunchservice.BuildLaunchReserve.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingPolicyResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingReserveStatusResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingsInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.service.ThingService;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/thing")
@RequiredArgsConstructor
@Tag(name = "예약대상 관련", description = "예약 대상 관련 API")
public class ThingController {

	private final ThingService thingService;

	@Operation(summary = "예약 대상의 정보 조회", description = "예약 대상에 대한 정보를 조회합니다")
	@GetMapping("/{thingId}")
	public ResponseEntity retrieveThingInfo(@PathVariable Long thingId) {

		RetrieveThingInfoResDto result = thingService.retrieveThingInfo(thingId);

		return ResponseUtil.createSuccessResponse(result);
	}

	@Operation(summary = "예약 대상의 예약 정책 조회", description = "예약 대상이 예약 시 가지고 있는 정책(룰)을 조회합니다")
	@GetMapping("/policy/{thingId}")
	public ResponseEntity retrieveThingPolicy(@PathVariable Long thingId) {

		RetrieveThingPolicyResDto result = thingService.retrieveThingPolicy(thingId);

		return ResponseUtil.createSuccessResponse(result);
	}

	@Operation(summary = "예약 대상 목록 조회", description = "예약 가능 대상의 목록과 간략한 정보를 조회합니다")
	@GetMapping
	public ResponseEntity retrieveThingsInfoList() {

		List<RetrieveThingsInfoResDto> result = thingService.retrieveThingsInfoList();

		return ResponseUtil.createSuccessResponse(result);
	}

	@Operation(summary = "예약 대상 현재 이용 가능 여부 조회", description = "예약 대상 현재 이용 가능 여부를 조회합니다.")
	@GetMapping("/{thingId}/status")
	public ResponseEntity retrieveStatus(@PathVariable Long thingId) {

		RetrieveThingReserveStatusResDto result = thingService.retrieveThingReserveStatus(
			thingId);

		return ResponseUtil.createSuccessResponse(result);

	}
}
