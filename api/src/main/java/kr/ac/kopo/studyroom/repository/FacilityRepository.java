package kr.ac.kopo.studyroom.repository;

import kr.ac.kopo.studyroom.domain.Facility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacilityRepository extends JpaRepository<Facility, Long> {

    List<Facility> findAllByOrderByFacilityId();
}
