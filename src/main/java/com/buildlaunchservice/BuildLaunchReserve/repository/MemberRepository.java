package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.util.Optional;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
	Optional<Member> findByEmail(String email);

	@Query("SELECT m FROM Member m JOIN FETCH m.center c WHERE m.id = :memberId")
	Optional<Member> findByIdWithCenter(@Param("memberId") Long memberId);

	Optional<Member> findByIdAndCenter(Long memberId, Center center);

}
