package com.trokr.notificacao;

import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacaoSimuladaAdapter implements NotificacaoPort {

    private final NotificacaoProperties props;
    private final SimulacaoNotificacao simulacao;

    @Override
    public void notificar(Long usuarioId, String mensagem) {

        if (simulacao.foraDoAr()) { // ← novo
            throw new NotificacaoIndisponivelException("Serviço de notificação fora do ar");
        }
        dormir(props.latenciaMs());

        // sorteia um número de 0 a 1: se for menor que a taxa, falha
        if (ThreadLocalRandom.current().nextDouble() < props.taxaFalha()) {
            throw new NotificacaoIndisponivelException("Serviço de notificação indisponível");
        }

        log.info("[NOTIFICACAO] Usuario {}: {}", usuarioId, mensagem);
    }

    private void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}