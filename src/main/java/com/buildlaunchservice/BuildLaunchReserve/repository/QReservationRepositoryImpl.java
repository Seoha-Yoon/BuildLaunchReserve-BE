package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.buildlaunchservice.BuildLaunchReserve.entity.QMember;
import com.buildlaunchservice.BuildLaunchReserve.entity.QReservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.model.ReserveStatusDto;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QReservationRepositoryImpl implements QReservationRepository{

	private final JPAQueryFactory jpaQueryFactory;

	public List<ReserveStatusDto> findByThingAndReservationDateAndStatus(Thing thing, LocalDate targetDate, Reservation.Status status){
		QReservation qReservation = QReservation.reservation;
		QMember qMember = QMember.member;

		return jpaQueryFactory.select(
				Projections.bean(ReserveStatusDto.class,
					qMember.nickname.as("nickname"),
					qMember.profileImageUrl.as("profileImageUrl"),
					qReservation.reservationStartTime.as("startTime"),
					qReservation.reservationEndTime.as("endTime")
					)
			)
			.from(qReservation)
			.innerJoin(qReservation.member, qMember)
			.on(qReservation.thing.eq(thing))
			.on(qReservation.reservationDate.eq(targetDate))
			.on(qReservation.status.eq(status))
			.fetch();
	}
}
