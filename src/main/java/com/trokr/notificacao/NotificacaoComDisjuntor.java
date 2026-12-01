package com.trokr.notificacao;

import com.trokr.service.LogEventoService;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class NotificacaoComDisjuntor implements NotificacaoPort {

    private final NotificacaoPort proximo;
    private final int limiteFalhas;
    private final Duration tempoAberto;
    private final LogEventoService logEventoService;

    private int falhasSeguidas = 0;
    private Instant abertoAte = null; // null = fechado

    @Override
    public synchronized void notificar(Long usuarioId, String mensagem) {
        // ABERTO: ainda dentro do tempo, nem chama o serviço
        if (abertoAte != null && Instant.now().isBefore(abertoAte)) {
            registrarPendente(usuarioId, mensagem);
            return;
        }

        // se abertoAte não é null aqui, o tempo passou: é a chamada de teste (meio-aberto)
        boolean meioAberto = abertoAte != null;

        try {
            proximo.notificar(usuarioId, mensagem);
            if (meioAberto) {
                log.info("Disjuntor FECHADO: o serviço voltou");
            }
            falhasSeguidas = 0;
            abertoAte = null;
        } catch (NotificacaoIndisponivelException ex) {
            if (meioAberto || ++falhasSeguidas >= limiteFalhas) {
                abertoAte = Instant.now().plus(tempoAberto);
                log.warn("Disjuntor ABERTO até {}", abertoAte);
            }
            throw ex; // o retry, por fora, decide o que fazer
        }
    }

    private void registrarPendente(Long usuarioId, String mensagem) {
        log.warn("Disjuntor aberto: notificação para o usuário {} ficou pendente", usuarioId);
        try {
            logEventoService.registrarEvento("NOTIFICACAO_PENDENTE", "WARN", "NotificacaoComDisjuntor",
                    Map.of("usuarioId", usuarioId, "mensagem", mensagem));
        } catch (Exception ex) {
            log.error("Não foi possível registrar a pendência", ex);
        }
    }
}