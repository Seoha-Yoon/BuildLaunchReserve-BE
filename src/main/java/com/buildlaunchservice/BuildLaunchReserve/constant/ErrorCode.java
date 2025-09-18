package com.buildlaunchservice.BuildLaunchReserve.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
	// S1XX: System Error
	TOKEN_EXPIRED(HttpStatus.BAD_REQUEST, "S001", "만료된 토큰입니다."),
	INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "S002", "Invalid parameter included"),
	RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "S003", "Resource not exists"),
	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "S004", "Internal server error"),
  	SLACK_CONNECTION_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "S005", "Slack API 통신 오류입니다."),
	COOKIE_REQUIRED(HttpStatus.BAD_REQUEST, "S006", "쿠키가 존재하지 않습니다."),

	// F1XX : Member API failure
	DUPLICATE_EMAIL(HttpStatus.OK ,"F101", "중복된 이메일입니다."),
	SLACK_AUTH_ERROR(HttpStatus.BAD_REQUEST, "F102", "slack 로그인 오류입니다."),
	INVALID_TOKEN_ERROR(HttpStatus.UNAUTHORIZED , "F103", "유효하지 않은 토큰입니다."),
	JWT_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED , "F104", "기한이 만료된 토큰입니다."),
	ATK_NOT_EXIST(HttpStatus.BAD_REQUEST, "F105", "Access 토큰이 존재하지 않습니다."),
	ALREADY_LOG_OUT(HttpStatus.BAD_REQUEST, "F106", "이미 로그아웃된 사용자입니다."),
	MEMBER_NOT_EXIST(HttpStatus.NOT_FOUND, "F107", "존재하지 않는 센터원입니다."),
	RTK_NOT_EXIST(HttpStatus.BAD_REQUEST, "F108", "Refresh 토큰이 존재하지 않습니다."),

	// F2XX : Organization API failure
	CENTER_NOT_FOUND(HttpStatus.NOT_FOUND, "F201", "해당 센터가 존재하지 않습니다."),
	TEAM_NOT_FOUND(HttpStatus.NOT_FOUND, "F202", "해당 팀이 존재하지 않습니다."),
	// F3XX : Reserve API failure
	RESERVE_THING_NOT_FOUND(HttpStatus.OK, "F301", "조회 예약 대상이 존재하지 않습니다."),
	RESERVE_MEMBER_NOT_FOUND(HttpStatus.OK, "F302", "예약자가 존재하지 않습니다."),
	RESERVE_NOT_FOUND(HttpStatus.OK, "F303", "예약내역이 존재하지 않습니다."),
	RESERVE_CANCEL_SNS_FAILED(HttpStatus.OK, "F304", "예약 취소 알림이 정상적으로 작동하지 않았습니다."),
	RESERVE_COMPLETE_SNS_FAILED(HttpStatus.OK, "F305", "예약 완료 알림이 정상적으로 작동하지 않았습니다."),
	RESERVE_FAILED(HttpStatus.OK, "F306", "예약 실패하였습니다."),
	RESERVE_ALREADY_EXIST(HttpStatus.OK, "F307", "예약이 이미 존재하여 예약이 불가능합니다."),
	RESERVE_AVAIL_COUNT_PER_DAY_EXCEED(HttpStatus.OK, "F308", "센터원당 일일 예약 가능 횟수를 초과하였습니다."),
	RESERVE_INTERVAL_MIN_NOT_MATCHED(HttpStatus.OK, "F309", "예약 간격이 예약 대상 정책에 정해진 간격과 일치하지 않습니다."),
	RESERVE_NOT_AVAIL_TIME(HttpStatus.OK, "F310", "예약 시간이 예약 대상의 가능 예약 시간에 존재하지 않습니다."),
	RESERVE_NOT_AVAIL_DAY(HttpStatus.OK, "F311", "예약 요일이 예약 대상의 가능 예약 요일에 존재하지 않습니다."),
	RESERVE_NOT_AVAIL_DURATION(HttpStatus.OK, "F312", "예약 기간이 아닙니다."),
	RESERVE_AFTER_END_TIME(HttpStatus.OK, "F313", "사용 시간이 10분 미만이 남은 경우, 예약할 수 없습니다."),

	// F4XX : Thing API failure
	THING_NOT_FOUND(HttpStatus.OK, "F401", "조회 예약 대상이 존재하지 않습니다."),

	// F5XX : Vacancy Alarm API failure
	VACANCY_ALARM_MEMBER_NOT_EXIST(HttpStatus.BAD_REQUEST, "F501", "존재하지 않는 센터원입니다."),
	VACANCY_ALARM_THING_NOT_EXIST(HttpStatus.BAD_REQUEST, "F502", "존재하지 않는 빈자리 알림 등록 대상압니다."),
	VACANCY_ALARM_TIME_ALREADY_EXIST(HttpStatus.BAD_REQUEST, "F503", "이미 등록된 빈자리 알림 시간대가 있습니다."),
	VACANCY_ALARM_NOT_EXIST(HttpStatus.BAD_REQUEST, "F504", "존재하지 않는 빈자리 알림 입니다."),
	VACANCY_ALARM_MAX_EXCEED(HttpStatus.BAD_REQUEST, "F505", "최대 등록 가능 빈자리 알림 수를 초과했습니다."),
	VACANCY_ALARM_DAYS_NOT_EXIST(HttpStatus.BAD_REQUEST, "F506", "요일은 최소 1개 이상 선택해야합니다.");



	private final HttpStatus httpStatus;
	private String statusCode;
	private final String message;

}