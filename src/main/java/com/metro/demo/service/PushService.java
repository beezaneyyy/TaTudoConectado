package com.metro.demo.service;

import com.google.firebase.messaging.*;
import com.metro.demo.event.AlertEvents;
import com.metro.demo.model.AlertPush;
import com.metro.demo.model.PushToken;
import com.metro.demo.model.SavedPlace;
import com.metro.demo.model.Station;
import com.metro.demo.model.Trip;
import com.metro.demo.model.enums.TripStatusEnum;
import com.metro.demo.model.request.PushTokenRequest;
import com.metro.demo.model.response.AlertResponse;
import com.metro.demo.repository.AlertPushRepository;
import com.metro.demo.repository.PushTokenRepository;
import com.metro.demo.repository.SavedPlaceRepository;
import com.metro.demo.repository.TripRepository;
import com.metro.demo.util.PushUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushService {

    private static final int FCM_BATCH = 500;
    private static final Set<MessagingErrorCode> DEAD_TOKEN =
            Set.of(MessagingErrorCode.UNREGISTERED, MessagingErrorCode.INVALID_ARGUMENT);

    private final PushTokenRepository tokenRepository;
    private final AlertPushRepository alertPushRepository;
    private final SavedPlaceRepository savedPlaceRepository;
    private final TripRepository tripRepository;
    private final StationService stationService;
    private final AlertEvents events;
    private final PushUtil util;
    private final ObjectProvider<FirebaseMessaging> messaging;

    public Mono<Void> saveToken(String userId, PushTokenRequest request) {
        return tokenRepository.save(PushToken.builder()
                        .token(request.token())
                        .userId(userId)
                        .lines(request.lines() == null ? Set.of() : request.lines())
                        .seriousOnly(Boolean.TRUE.equals(request.seriousOnly()))
                        .updatedAt(Instant.now())
                        .build())
                .then();
    }

    public Mono<Void> deleteToken(String userId, String token) {
        return tokenRepository.deleteByTokenAndUserId(token, userId);
    }

    // Escuta os alertas que ja vao pro SSE e manda push quando um deles chega a 10 confirmacoes.
    @EventListener(ApplicationReadyEvent.class)
    public void listen() {
        if (messaging.getIfAvailable() == null) {
            log.warn("Push desligado: defina FIREBASE_CREDENTIALS com o JSON da conta de servico");
            return;
        }
        events.stream()
                .filter(util::shouldPush)
                .concatMap(alert -> notifyAlert(alert)
                        .onErrorResume(e -> {
                            log.error("Falha ao mandar push do alerta {}", alert.id(), e);
                            return Mono.empty();
                        }))
                .subscribe();
    }

    private Mono<Void> notifyAlert(AlertResponse alert) {
        // insert falha se o push desse alerta ja saiu: assim manda uma vez so
        return alertPushRepository.insert(new AlertPush(alert.id(), Instant.now()))
                .onErrorResume(DuplicateKeyException.class, e -> Mono.empty())
                .flatMapMany(sent -> Flux.merge(
                        tokenRepository.findByLinesContaining(alert.line()),
                        targets(alert).collectList()
                                .filter(users -> !users.isEmpty())
                                .flatMapMany(tokenRepository::findByUserIdIn)))
                .filter(token -> !token.seriousOnly() || util.isSerious(alert))
                .map(PushToken::token)
                .distinct()
                .buffer(FCM_BATCH)
                .concatMap(tokens -> send(alert, tokens))
                .then();
    }

    // Alem de quem marcou a linha no perfil: quem tem casa/trabalho/favorito numa estacao da linha, e quem esta em viagem passando por ela.
    private Flux<String> targets(AlertResponse alert) {
        return stationService.getStationsByLine(alert.line())
                .map(Station::id)
                .collectList()
                .flatMapMany(ids -> Flux.merge(
                        savedPlaceRepository.findByStationIdIn(ids).map(SavedPlace::userId),
                        tripRepository.findByStatusAndPathIn(TripStatusEnum.ON_ROUTE, ids).map(Trip::userId)))
                .distinct();
    }

    private Mono<Void> send(AlertResponse alert, List<String> tokens) {
        MulticastMessage message = MulticastMessage.builder()
                .addAllTokens(tokens)
                .setNotification(Notification.builder()
                        .setTitle(util.title(alert))
                        .setBody(util.body(alert))
                        .build())
                .putData("kind", "alert")
                .putData("alertId", alert.id())
                .putData("line", alert.line().name())
                .putData("stationId", alert.stationId() == null ? "" : alert.stationId())
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setNotification(AndroidNotification.builder()
                                .setChannelId("alertas")
                                .setTag(alert.id())
                                .build())
                        .build())
                .build();
        return Mono.fromCallable(() -> messaging.getObject().sendEachForMulticast(message))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(result -> {
                    log.info("Push do alerta {}: {} enviados, {} falharam", alert.id(),
                            result.getSuccessCount(), result.getFailureCount());
                    return removeDead(tokens, result.getResponses());
                });
    }

    private Mono<Void> removeDead(List<String> tokens, List<SendResponse> responses) {
        return Flux.range(0, responses.size())
                .filter(i -> !responses.get(i).isSuccessful()
                        && responses.get(i).getException() != null
                        && DEAD_TOKEN.contains(responses.get(i).getException().getMessagingErrorCode()))
                .map(tokens::get)
                .flatMap(tokenRepository::deleteById)
                .then();
    }
}
