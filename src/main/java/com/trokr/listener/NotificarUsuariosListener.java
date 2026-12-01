package com.trokr.listener;

import com.trokr.event.TrocaConcluidaEvent;
import com.trokr.notificacao.NotificacaoPort;
import com.trokr.service.LogEventoService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificarUsuariosListener {

    private final NotificacaoPort notificacaoPort;
    private final LogEventoService logEventoService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoConcluirTroca(TrocaConcluidaEvent event) {
        String mensagem = "Sua troca (proposta " + event.propostaId() + ") foi concluída!";
        notificar(event.usuarioDonoId(), mensagem);
        notificar(event.usuarioInteressadoId(), mensagem);
    }

    private void notificar(Long usuarioId, String mensagem) {
        try {
            notificacaoPort.notificar(usuarioId, mensagem);
        } catch (Exception ex) {
            // esgotou as tentativas: a troca já foi concluída, então NÃO propaga
            log.error("Notificação para o usuário {} falhou", usuarioId, ex);
            registrarFalha(usuarioId, mensagem, ex);
        }
    }

    private void registrarFalha(Long usuarioId, String mensagem, Exception ex) {
        try {
            logEventoService.registrarEvento("NOTIFICACAO_FALHA", "ERROR", "NotificarUsuariosListener",
                    Map.of("usuarioId", usuarioId,
                            "mensagem", mensagem,
                            "erro", String.valueOf(ex.getMessage())));
        } catch (Exception e) {
            log.error("Não foi possível registrar a falha da notificação", e);
        }
    }
}