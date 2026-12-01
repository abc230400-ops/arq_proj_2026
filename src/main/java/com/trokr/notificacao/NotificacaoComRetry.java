package com.trokr.notificacao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class NotificacaoComRetry implements NotificacaoPort {

    private final NotificacaoPort proximo;   // a porta que ela envolve
    private final int maxTentativas;
    private final long esperaInicialMs;

    @Override
    public void notificar(Long usuarioId, String mensagem) {
        long espera = esperaInicialMs;

        for (int tentativa = 1; ; tentativa++) {
            try {
                proximo.notificar(usuarioId, mensagem);
                return; // deu certo, acabou
            } catch (NotificacaoIndisponivelException ex) {
                // esgotou as tentativas: desiste e repassa o erro
                if (tentativa >= maxTentativas) {
                    throw ex;
                }
                log.warn("Tentativa {} para o usuário {} falhou, nova tentativa em {} ms",
                        tentativa, usuarioId, espera);
                dormir(espera);
                espera *= 2; // 200, 400, 800...: o backoff exponencial
            }
        }
    }

    private void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}