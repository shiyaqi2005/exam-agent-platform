package com.examagent.user.service;

import com.examagent.user.repository.StudyProfileRepository;
import com.examagent.user.vo.StudyProfileResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserStudyService {

    private final StudyProfileRepository studyProfileRepository;

    public UserStudyService(StudyProfileRepository studyProfileRepository) {
        this.studyProfileRepository = studyProfileRepository;
    }

    public List<StudyProfileResponse> listStudyProfiles(Long userId) {
        return studyProfileRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(studyProfile -> new StudyProfileResponse(
                        studyProfile.getId(),
                        studyProfile.getCourse().getId(),
                        studyProfile.getCourse().getTitle(),
                        studyProfile.getCourse().getCourseCode(),
                        studyProfile.getCourse().getOwnerUser().getId(),
                        studyProfile.getCurrentStage().name(),
                        studyProfile.getStatus().name(),
                        studyProfile.getOverallProgress(),
                        studyProfile.getLastStudiedAt(),
                        studyProfile.getCreatedAt(),
                        studyProfile.getUpdatedAt()
                ))
                .toList();
    }
}
