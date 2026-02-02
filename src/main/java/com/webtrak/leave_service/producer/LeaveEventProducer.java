package com.webtrak.leave_service.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webtrak.leave_service.event.LeaveEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaveEventProducer {

    private static final String TOPIC = "leave-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void publishLeaveEvent(LeaveEvent event) {

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, payload);

            System.out.println("Leave event published: " + payload);

        } catch (Exception ex) {
            System.err.println(
                    "Failed to publish leave event: " + ex.getMessage()
            );
        }
    }
}
