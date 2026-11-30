package com.preppilot.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MockTestRepository extends JpaRepository<MockTest, Long> {
    List<MockTest> findTop30ByExamTypeOrderByCreatedAtDesc(String examType);
    long countByExamType(String examType);
}
