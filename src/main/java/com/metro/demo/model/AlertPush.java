package com.metro.demo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

// Marca que o push de um alerta ja saiu, para nao mandar de novo.
@Document("alertPushes")
public record AlertPush(
        @Id String alertId,
        Instant sentAt
) {
}
