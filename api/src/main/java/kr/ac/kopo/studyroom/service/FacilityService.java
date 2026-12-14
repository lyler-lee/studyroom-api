package kr.ac.kopo.studyroom.service;

import kr.ac.kopo.studyroom.dto.facility.FindAllFacilityResponseDto;
import kr.ac.kopo.studyroom.repository.FacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FacilityService {

    private final FacilityRepository facilityRepository;

    public List<FindAllFacilityResponseDto> findAllFacility() {
        return facilityRepository.findAllByOrderByFacilityId().stream()
                .map(f -> new FindAllFacilityResponseDto(f.getFacilityId(), f.getName()))
                .toList();
    }
}
