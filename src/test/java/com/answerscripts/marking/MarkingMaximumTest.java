package com.answerscripts.marking;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import com.answerscripts.marking.MarkingService.MarkRow;
import com.answerscripts.rubric.RubricService.RubricUnit;
import org.junit.jupiter.api.Test;

class MarkingMaximumTest {

    @Test
    void rejectsMarksAboveTheModelMaximumOrTheRubricMaximum() {
        List<RubricUnit> rubric = List.of(new RubricUnit("Q1", new BigDecimal("5")));

        assertThrows(RuntimeException.class,
                () -> MarkingService.requireWithinMaximum(List.of(mark("Q1", "5", "6")), List.of()));
        assertThrows(RuntimeException.class,
                () -> MarkingService.requireWithinMaximum(List.of(mark("1", "10", "6")), rubric));
        assertDoesNotThrow(
                () -> MarkingService.requireWithinMaximum(List.of(mark("Q1", "5", "5"), mark("Q2", "2", "2")), rubric));
    }

    private static MarkRow mark(String question, String maximum, String awarded) {
        return new MarkRow(question, new BigDecimal(maximum), new BigDecimal(awarded), "");
    }
}
