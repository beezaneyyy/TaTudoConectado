package com.metro.demo.controller;

import com.metro.demo.model.request.PushTokenRequest;
import com.metro.demo.service.PushService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class PushController {

    private final PushService service;

    @PutMapping("/me/push-token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> saveToken(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PushTokenRequest request) {
        return service.saveToken(jwt.getSubject(), request);
    }

    // Botao "Mandar notificacao de teste" do perfil: so chega nos aparelhos de quem pediu
    @PostMapping("/me/push-test")
    public Mono<Map<String, Integer>> sendTest(@AuthenticationPrincipal Jwt jwt) {
        return service.sendTest(jwt.getSubject()).map(sent -> Map.of("sent", sent));
    }

    @DeleteMapping("/me/push-token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteToken(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PushTokenRequest request) {
        return service.deleteToken(jwt.getSubject(), request.token());
    }
}
