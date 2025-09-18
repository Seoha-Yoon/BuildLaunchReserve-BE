package com.buildlaunchservice.BuildLaunchReserve.enums;

/**
 * 각 클래스의 공통 코드 Enum -> 전역에서 관리 가능한 Enum으로 전환하기 위한 interface
 * 24.3.31 Ray 작업중
 */
public interface BaseCodeEnum{
	String getCode();
	String getDescription();
}
