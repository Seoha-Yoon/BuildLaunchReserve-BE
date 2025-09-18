package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.util.Optional;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CenterRepository extends JpaRepository<Center, Long> {

	Optional<Center> findCenterByName(Center.CenterName name);
}
