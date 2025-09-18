package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.time.LocalDate;
import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.model.ReserveStatusDto;

public interface QReservationRepository {
	public List<ReserveStatusDto> findByThingAndReservationDateAndStatus(Thing thing, LocalDate targetDate, Reservation.Status status);
}
