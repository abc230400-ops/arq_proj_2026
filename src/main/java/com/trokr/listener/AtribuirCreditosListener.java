package com.trokr.listener;

import com.trokr.event.TrocaConcluidaEvent;
import com.trokr.exception.RecursoNaoEncontradoException;
import com.trokr.model.Proposta;
import com.trokr.repository.PropostaRepository;
import com.trokr.repository.UsuarioRepository;
import com.trokr.service.CalculadoraCreditoService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AtribuirCreditosListener {

    private final PropostaRepository propostaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CalculadoraCreditoService calculadora;

    @EventListener
    public void aoConcluirTroca(TrocaConcluidaEvent event) {
        Proposta contraproposta = propostaRepository.findById(event.propostaId()).orElseThrow();
        Proposta original = contraproposta.getPropostaAnterior();

        // cada um ganha pelo item que ofereceu
        int creditoInteressado = calculadora.calcular(contraproposta.getItem());
        int creditoDono = calculadora.calcular(original.getItem());

        creditar(event.usuarioInteressadoId(), creditoInteressado);
        creditar(event.usuarioDonoId(), creditoDono);
    }

    private void creditar(Long usuarioId, int valor) {
        int linhas = usuarioRepository.adicionarCreditos(usuarioId, valor);
        if (linhas != 1) {
            throw new RecursoNaoEncontradoException("USUARIO_NAO_ENCONTRADO",
                    "Usuário não encontrado com id " + usuarioId);
        }
    }
}