package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, QReservationRepository {
	Optional<Reservation> findByThingAndMemberAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(Thing thing, Member member, LocalDate reservationDate, LocalTime reservationStartTime, LocalTime reservationEndTime, Reservation.Status status);
	Optional<Reservation> findByThingAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(Thing thing, LocalDate reservationDate, LocalTime reservationStartTime, LocalTime reservationEndTime, Reservation.Status status);
	Long countByThingAndMemberAndReservationDateAndStatus(Thing thing, Member member, LocalDate reservationDate, Reservation.Status status);
	List<Reservation> findAllByMemberIdAndStatusEqualsAndReservationDateIsGreaterThanOrderByReservationDate(Long memberId, Reservation.Status status, LocalDate startDate);
	List<Reservation> findAllByMemberIdAndStatusEqualsAndReservationDateBetweenOrderByReservationDate(Long memberId, Reservation.Status status, LocalDate startDate, LocalDate EndDate);
	List<Reservation> findAllByMemberIdAndStatusEqualsAndReservationDateEqualsAndReservationStartTimeIsGreaterThanOrderByReservationDate(Long memberId, Reservation.Status status, LocalDate startDate, LocalTime reservationStartTime);

	boolean existsByThingAndReservationDateAndReservationStartTimeLessThanAndReservationEndTimeGreaterThanAndAndStatus(Thing thing, LocalDate reservationDate, LocalTime curTime1, LocalTime curTime2, Reservation.Status status);

}
