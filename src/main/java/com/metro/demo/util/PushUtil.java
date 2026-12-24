package com.metro.demo.util;

import com.metro.demo.model.enums.AlertTypeEnum;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.response.AlertResponse;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PushUtil {

    // Mesma regra do app: so vale relato de multidao com 10 ou mais confirmacoes.
    public static final int MIN_CONFIRMATIONS = 10;

    private static final Map<LineEnum, String> LINES = Map.ofEntries(
            Map.entry(LineEnum.BLUE, "Linha 1-Azul"),
            Map.entry(LineEnum.GREEN, "Linha 2-Verde"),
            Map.entry(LineEnum.RED, "Linha 3-Vermelha"),
            Map.entry(LineEnum.YELLOW, "Linha 4-Amarela"),
            Map.entry(LineEnum.LILAC, "Linha 5-Lilás"),
            Map.entry(LineEnum.ORANGE, "Linha 6-Laranja"),
            Map.entry(LineEnum.RUBY, "Linha 7-Rubi"),
            Map.entry(LineEnum.DIAMOND, "Linha 8-Diamante"),
            Map.entry(LineEnum.EMERALD, "Linha 9-Esmeralda"),
            Map.entry(LineEnum.TURQUOISE, "Linha 10-Turquesa"),
            Map.entry(LineEnum.CORAL, "Linha 11-Coral"),
            Map.entry(LineEnum.SAPPHIRE, "Linha 12-Safira"),
            Map.entry(LineEnum.JADE, "Linha 13-Jade"),
            Map.entry(LineEnum.SILVER, "Linha 15-Prata"),
            Map.entry(LineEnum.GOLD, "Linha 17-Ouro"));

    private static final Map<AlertTypeEnum, String> TYPES = Map.ofEntries(
            Map.entry(AlertTypeEnum.TOILET_CLOSED, "Banheiro fechado"),
            Map.entry(AlertTypeEnum.AIR_CONDITIONING, "Ar-condicionado com problema"),
            Map.entry(AlertTypeEnum.ESCALATOR_OUT, "Escada rolante parada"),
            Map.entry(AlertTypeEnum.ELEVATOR_OUT, "Elevador parado"),
            Map.entry(AlertTypeEnum.CROWDED, "Muito cheio"),
            Map.entry(AlertTypeEnum.GATE_PROBLEM, "Problema nas catracas"),
            Map.entry(AlertTypeEnum.SLOW, "Trens andando devagar"),
            Map.entry(AlertTypeEnum.FAULTY_DOOR, "Porta com defeito"),
            Map.entry(AlertTypeEnum.TRACK_BLOCKED, "Via bloqueada"),
            Map.entry(AlertTypeEnum.STOPPED, "Trens parados"),
            Map.entry(AlertTypeEnum.FLOODING, "Alagamento"),
            Map.entry(AlertTypeEnum.POWER_OUTAGE, "Falta de energia"));

    // Avisa so o que atrasa a viagem (penalty > 0): banheiro fechado nao vira push.
    public boolean shouldPush(AlertResponse alert) {
        return alert.active()
                && alert.confirmations() >= MIN_CONFIRMATIONS
                && alert.type().penalty() > 0;
    }

    // "So problemas graves": via bloqueada, trens parados, alagamento, falta de energia.
    public boolean isSerious(AlertResponse alert) {
        return alert.type().penalty() >= 10;
    }

    public String title(AlertResponse alert) {
        return LINES.getOrDefault(alert.line(), alert.line().name()) + ": "
                + TYPES.getOrDefault(alert.type(), alert.type().name()).toLowerCase();
    }

    public String body(AlertResponse alert) {
        String where = alert.toStationName() != null
                ? "Entre " + alert.stationName() + " e " + alert.toStationName()
                : alert.stationName() != null ? "Em " + alert.stationName() : "Na linha";
        return where + ". Confirmado por quem está lá agora.";
    }
}
