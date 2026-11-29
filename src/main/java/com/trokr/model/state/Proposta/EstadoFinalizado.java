package com.trokr.model.state.Proposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoFinalizado implements EstadoProposta {

    @Override
    public void irParaRascunho(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaHomologacao(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaAtiva(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaNegociado(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaFinalizado(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido, pois a proposta já está finalizada");
    }

    @Override
    public void irParaCancelado(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public boolean isPodeMudar() {
        return false;
    }

    @Override
    public StatusProposta getStatus() {
        return StatusProposta.FINALIZADO;
    }
}
