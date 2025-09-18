package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.util.Optional;
import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ThingRepository extends JpaRepository<Thing, Long> {
	@Query("SELECT t FROM Thing t JOIN FETCH t.policy p where t.id = :thingId")
	Optional<Thing> findByIdWithFetchJoin(@Param("thingId") Long thingId);
	List<Thing> findAllByStatusEquals(Thing.Status status);
	Optional<Thing> findByIdAndStatus(Long id, Thing.Status status);

}
