package com.preppilot.tutorial;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TutorialRepository extends JpaRepository<Tutorial, Long> {
    List<Tutorial> findTop20ByExamTypeOrderByCreatedAtDesc(String examType);
    long countByExamType(String examType);
}
