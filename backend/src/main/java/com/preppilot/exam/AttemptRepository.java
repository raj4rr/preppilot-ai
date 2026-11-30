package com.preppilot.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findTop10ByTest_ExamTypeOrderBySubmittedAtDesc(String examType);
    long countByTest_ExamType(String examType);
}
