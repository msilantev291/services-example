package offer.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import offer.data.dto.OfferDto;
import offer.data.enums.Grade;
import offer.data.event.CalculationCompletedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class OfferServiceIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void calculationTest() throws Exception {
        Integer candidateId = 1;
        UUID eventId = UUID.randomUUID();
        BigDecimal minSalary = new BigDecimal(200000);
        BigDecimal maxSalary = new BigDecimal(1000000);
        CalculationCompletedEvent event = new CalculationCompletedEvent(eventId,
                candidateId,
                Grade.SENIOR,
                3.5,
                minSalary,
                maxSalary);
        kafkaTemplate.send("complete-calculation", String.valueOf(candidateId), objectMapper.writeValueAsString(event));
        Thread.sleep(2000);

        MvcResult mvcResult = mockMvc.perform(get("/offers/{candidateId}", candidateId)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();
        String jsonResponse = mvcResult.getResponse().getContentAsString();
        List<OfferDto> offerDtos = objectMapper.readValue(jsonResponse, new TypeReference<List<OfferDto>>() {
        });
        assertEquals(1, offerDtos.size());
        OfferDto offerDto = offerDtos.get(0);
        assertEquals(1, offerDto.candidateId());
        int compareMinSalary = offerDto.salary().compareTo(minSalary);
        assertThat(compareMinSalary <= 0);
        int compareMaxSalary = offerDto.salary().compareTo(maxSalary);
        assertThat(compareMaxSalary >= 0);

        mockMvc.perform(get("/offer/{offerId}", offerDto.offerId())).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(offerDto)));
    }
}
