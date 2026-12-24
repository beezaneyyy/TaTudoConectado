package com.metro.demo.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder(toBuilder = true)
public record VoteRequest (
        @NotNull boolean stillThere
)
{}
