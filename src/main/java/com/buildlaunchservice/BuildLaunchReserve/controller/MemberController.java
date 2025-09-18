package com.buildlaunchservice.BuildLaunchReserve.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.UpdateMemberInfoReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveMemberInfoResDto;

import com.buildlaunchservice.BuildLaunchReserve.constant.SuccessResponseStatus;
import com.buildlaunchservice.BuildLaunchReserve.model.MypageInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.ResponseDto;

import com.buildlaunchservice.BuildLaunchReserve.service.MemberService;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
@Tag(name = "마이페이지 관리", description = "사용자 정보 및 본인 예약 정보 관련 API")
public class MemberController {

	private final MemberService memberService;

	@Operation(summary = "센터원 정보 조회", description = "센터원 기본 정보(센터, 팀, 닉네임, email) 조회")
	@GetMapping("/info")
	public ResponseEntity retrieveMemberInfo(HttpServletRequest request) {
		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		RetrieveMemberInfoResDto result = memberService.retrieveMemberInfo(memberId);
		return ResponseUtil.createSuccessResponse(result);
	}

	@Operation(summary = "센터원 정보 업데이트", description = "센터원 기본 정보(센터, 팀) 수정")
	@PutMapping("/info")
	public ResponseEntity<ResponseDto<MypageInfoResDto>> updateMemberInfo(HttpServletRequest request, @RequestBody
		UpdateMemberInfoReqDto requestBody) {
		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		memberService.updateMemberInfo(memberId, requestBody.getNickname(), requestBody.getTeamId());
		return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS);

	}

	@Operation(summary = "마이페이지 조회", description = "마이페이지(회원정보, 예정된 예약, 현재 기준 월 예약내역) 조회")
	@GetMapping("/mypage")
	public ResponseEntity<ResponseDto<MypageInfoResDto>> retrieveMypageInfo(HttpServletRequest request) {
		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());
		MypageInfoResDto mypageInfoRes = memberService.getMypageInfo(memberId);
		return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS, mypageInfoRes);

	}

}
