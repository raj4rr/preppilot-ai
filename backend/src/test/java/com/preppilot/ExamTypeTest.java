package com.preppilot;

import com.preppilot.common.ExamType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExamTypeTest {
    @Test
    void acceptsCaseInsensitiveExamNames() {
        assertEquals(ExamType.IELTS, ExamType.from("ielts"));
        assertEquals(ExamType.UPSC, ExamType.from("UPSC"));
    }

    @Test
    void rejectsUnsupportedExamNames() {
        assertThrows(IllegalArgumentException.class, () -> ExamType.from("SAT"));
    }
}
