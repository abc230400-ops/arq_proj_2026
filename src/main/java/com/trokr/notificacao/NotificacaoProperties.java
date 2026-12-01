package com.trokr.notificacao;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trokr.notificacao")
public record NotificacaoProperties(
        double taxaFalha,
        long latenciaMs,
        int maxTentativas,
        long esperaInicialMs,
        int limiteFalhas,
        Duration tempoAberto) {
}