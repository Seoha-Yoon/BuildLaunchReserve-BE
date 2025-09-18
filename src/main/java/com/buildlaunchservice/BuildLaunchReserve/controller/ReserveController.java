package com.buildlaunchservice.BuildLaunchReserve.controller;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateReservationReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.DeleteReserveReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.CreateReservationResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveReserveStatusAnonymousResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveReserveStatusResDto;
import com.buildlaunchservice.BuildLaunchReserve.service.ReserveService;
import com.buildlaunchservice.BuildLaunchReserve.service.facade.RedissonLockFacade;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reserve")
@RequiredArgsConstructor
@Tag(name = "예약 관련", description = "예약 관련 API")
public class ReserveController {

	private final ReserveService reserveService;

	private final RedissonLockFacade reserveServiceFacade;

	@Operation(summary = "예약 대상 일 예약 현황 조회", description = "예약 대상의 특정일의 시간대별 예약자,대기자의 리스트 조회")
	@GetMapping("/{thingId}")
	public ResponseEntity retrieveReserveStatus(@PathVariable Long thingId, @RequestParam @NotEmpty Integer year,
		@RequestParam @NotEmpty Integer month, @RequestParam @NotEmpty Integer day, @RequestParam(required = false, defaultValue = "false") boolean anonymous) {

		LocalDate targetDate = LocalDate.of(year, month, day);

		if(anonymous == false){
			// 기명 조회
			RetrieveReserveStatusResDto result = this.reserveService.retrieveReserveStatus(thingId,
				targetDate);
			return ResponseUtil.createSuccessResponse(result);

		} else{
			//익명 조회
			RetrieveReserveStatusAnonymousResDto result = this.reserveService.retrieveReserveStatusAnonymous(
				thingId, targetDate);
			return ResponseUtil.createSuccessResponse(result);
		}

	}

	@Operation(summary = "예약 대상 예약 하기", description = "예약 대상에 대해서 사용 예약")
	@PostMapping("/{thingId}")
	public ResponseEntity createReserve(HttpServletRequest request, @PathVariable Long thingId,
		@RequestBody CreateReservationReqDto createReservationReqDto) {

		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		CreateReservationResDto result = reserveServiceFacade.createReservation(thingId, memberId,
			createReservationReqDto);

		return ResponseUtil.createSuccessResponse(result);
	}

	@Operation(summary = "예약 취소", description = "예약대상에 대한 예약자의 예약 취소")
	@DeleteMapping("/{thingId}/cancel")
	public ResponseEntity deleteReserve(HttpServletRequest request, @PathVariable Long thingId,
		@RequestBody DeleteReserveReqDto deleteReserveReqDto) {

		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		reserveService.deleteReserve(thingId, memberId, deleteReserveReqDto);

		return ResponseUtil.createSuccessResponse();
	}

}
