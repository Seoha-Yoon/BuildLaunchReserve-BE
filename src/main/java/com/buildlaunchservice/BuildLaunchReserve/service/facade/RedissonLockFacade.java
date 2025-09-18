package com.buildlaunchservice.BuildLaunchReserve.service.facade;

import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateReservationReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.CreateReservationResDto;
import com.buildlaunchservice.BuildLaunchReserve.service.ReserveService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RedissonLockFacade {

	private final RedissonClient redissonClient;
	private final ReserveService reserveService;

	@Value("${redis.lock.prefix.reserve}")
	private String lockKeyPrefix;


	public CreateReservationResDto createReservation(Long thingId, Long memberId, CreateReservationReqDto createReservationReqDto) {
		final String lockName = lockKeyPrefix + Long.toString(thingId) + createReservationReqDto.getReserveDate().toString() + ":lock";
		final RLock lock = redissonClient.getLock(lockName);
		CreateReservationResDto result = null;

		try{
			if (!lock.tryLock(2, 4, TimeUnit.SECONDS)) {
				throw new RestApiException(ErrorCode.RESERVE_FAILED);
			}

			result = reserveService.createReservation(thingId, memberId,
				createReservationReqDto);


		} catch (InterruptedException e) {

		}finally {
			if (lock != null && lock.isLocked()) {
				lock.unlock();
			}
		}

		return result;

	}
}
