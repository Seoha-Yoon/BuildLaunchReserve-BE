package com.buildlaunchservice.BuildLaunchReserve.reserve;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.service.facade.RedissonLockFacade;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateReservationReqDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.CenterRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;

@SpringBootTest
public class CreateReserveTest {

	@Autowired
	private RedissonLockFacade reserveService;

	@Autowired
	private ReservationRepository reservationRepository;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private CenterRepository centerRepository;

	@Autowired
	private ThingRepository thingRepository;

	private LocalDate reserveDate = LocalDate.now();
	private LocalTime reserveStartTime = LocalTime.of(15, 0, 0);
	private LocalTime reserveEndTime = LocalTime.of(15, 30, 0);

	@BeforeEach
	void beforeAll() {

		Center center = centerRepository.findCenterByName(Center.CenterName.BUILD).get();

		for(int i=1; i<=100; i++){
			Member member = Member.builder()
				.email("test" + i + "@test.com")
				.nickname("testNickName" + i)
				.center(center)
				.slackUserId("testSlack" + i)
				.status(Member.Status.ACTIVE)
				.build();
			this.memberRepository.save(member);
		}
	}

	@AfterEach
	void afterAll() {

		for(int i=1; i<=100; i++){
			Member member = memberRepository.findByEmail("test" + i + "@test.com").get();
			this.memberRepository.delete(member);
		}

	}

	@DisplayName("예약하기 기능 정상작동 확인")
	@Test
	void reserve() throws Exception {
		Thing thing = thingRepository.findById(1L).get();
		Member member = memberRepository.findById(1L).get();

		System.out.println(member.getId());

		CreateReservationReqDto dto = CreateReservationReqDto.builder()
			.reserveDate(reserveDate).startTime(reserveStartTime).endTime(reserveEndTime).build();
		reserveService.createReservation(thing.getId(), member.getId(), dto);

		Reservation reservation = reservationRepository.findByThingAndMemberAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(
			thing, member, reserveDate, reserveStartTime, reserveEndTime, Reservation.Status.COMPLETE
		).get();

		Assertions.assertThat(reservation.getReservationDate()).isEqualTo(reserveDate.toString());
		Assertions.assertThat(reservation.getReservationStartTime()).isEqualTo(reserveStartTime.toString());
		Assertions.assertThat(reservation.getReservationEndTime()).isEqualTo(reserveEndTime.toString());
	}

	@DisplayName("예약하기 기능 동시성 테스트 정상작동 확인")
	@Test
	void reserveConcurrency() throws InterruptedException {

		Thing thing = thingRepository.findById(1L).get();

		CreateReservationReqDto dto = CreateReservationReqDto.builder()
			.reserveDate(reserveDate).startTime(reserveStartTime).endTime(reserveEndTime).build();

		// thread 관련 세팅
		final int request = 100;
		final CountDownLatch countDownLatch = new CountDownLatch(request);
		List<Thread> workers = new ArrayList<>();

		for(int i=1; i<=100; i++) {
			Member member = memberRepository.findByEmail("test" + i + "@test.com").get();
			workers.add(new Thread(new Worker(member, countDownLatch, thing, dto)));
		}

		workers.forEach(Thread::start);
		countDownLatch.await();

		long count = reservationRepository.findByThingAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(
			thing, dto.getReserveDate(), dto.getStartTime(), dto.getEndTime(), Reservation.Status.COMPLETE
		).stream().count();

		Assertions.assertThat(count).isEqualTo(1L);

		// 예약 삭제
		reservationRepository.delete(reservationRepository.findByThingAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(
			thing, dto.getReserveDate(), dto.getStartTime(), dto.getEndTime(), Reservation.Status.COMPLETE
		).get());

	}

	private class Worker implements Runnable {
		private Member member;
		private CountDownLatch countDownLatch;
		private Thing thing;

		private CreateReservationReqDto dto;

		public Worker(Member member, CountDownLatch countDownLatch, Thing thing, CreateReservationReqDto dto) {
			this.member = member;
			this.countDownLatch = countDownLatch;
			this.thing = thing;
			this.dto = dto;
		}

		@Override
		public void run() {
			String threadName = Thread.currentThread().getName();
			System.out.println();
			try{
				reserveService.createReservation(this.thing.getId(), this.member.getId(), dto);
				System.out.println("[" + threadName + "] " + "SUCCESS - 예약 성공!");
			} catch (Exception e) {
				System.out.println("[" + threadName + "] " + "FAIL - " + e.getMessage());
			} finally {
				this.countDownLatch.countDown();
			}

		}
	}

}
