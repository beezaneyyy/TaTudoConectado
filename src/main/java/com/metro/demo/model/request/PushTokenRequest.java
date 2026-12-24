package com.metro.demo.model.request;

import com.metro.demo.model.enums.LineEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PushTokenRequest(
        @NotBlank @Size(max = 4096) String token,
        @Size(max = 20) Set<LineEnum> lines,
        Boolean seriousOnly
) {
}
