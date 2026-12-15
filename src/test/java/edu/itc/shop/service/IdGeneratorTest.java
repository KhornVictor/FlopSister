
package edu.itc.shop.service;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

class IdGeneratorTest {

    private static final Set<String> GENERATED_IDS = new HashSet<>();

    private final IdGenerator idGenerator = new IdGenerator();

    @RepeatedTest(
        value = 200,
        name = "id {currentRepetition}/{totalRepetitions}"
    )
    void generatesUniqueOrderIds(RepetitionInfo repetitionInfo) {
        String id = idGenerator.nextOrderId();

        assertTrue(
            id.matches("ORD-[0-9A-Z]{8}"),
            "Invalid order ID at repetition "
                + repetitionInfo.getCurrentRepetition()
                + ": " + id
        );

        assertTrue(
            GENERATED_IDS.add(id),
            "Duplicate order ID at repetition "
                + repetitionInfo.getCurrentRepetition()
                + ": " + id
        );
    }
}
