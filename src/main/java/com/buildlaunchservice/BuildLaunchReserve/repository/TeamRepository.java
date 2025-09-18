package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.util.Optional;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
	Optional<Team> findTeamByName(String name);
	Optional<Team> findByIdAndStatus(Long id, Team.Status status);
	Optional<Team> findTeamByCenterAndName(Center center, String name);
}
