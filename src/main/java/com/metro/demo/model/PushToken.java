package com.metro.demo.model;

import com.metro.demo.model.enums.LineEnum;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Set;

// O id eh o proprio token: um aparelho pertence a um usuario so.
// lines = "Avisar sobre as minhas linhas"; seriousOnly = "So problemas graves" (ajustes do perfil).
@Document("pushTokens")
@Builder(toBuilder = true)
public record PushToken(
        @Id String token,
        @Indexed String userId,
        @Indexed Set<LineEnum> lines,
        boolean seriousOnly,
        Instant updatedAt
) {
}
