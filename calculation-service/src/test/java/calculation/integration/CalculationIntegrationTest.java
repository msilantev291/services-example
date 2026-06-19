package calculation.integration;

import calculation.data.enums.Grade;
import calculation.data.event.CandidateCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CalculationIntegrationTest extends IntegrationTestBase {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void calculationTest() {
        Integer candidateId = 1;
        CandidateCreatedEvent candidateCreatedEvent = new CandidateCreatedEvent(UUID.randomUUID(),
                candidateId,
                "Vasily",
                "Pupkin",
                Grade.SENIOR,
                3.5,
                new BigDecimal(200000.12),
                LocalDateTime.now());
        kafkaTemplate.send("create-candidate", String.valueOf(candidateId), candidateCreatedEvent);
    }
}
