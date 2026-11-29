package com.trokr.model.state.Proposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoAtiva implements EstadoProposta {

    @Override
    public void irParaRascunho(Proposta proposta) {
        proposta.mudarEstadoPara(new EstadoRascunho(), StatusProposta.RASCUNHO);
    }

    @Override
    public void irParaHomologacao(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaAtiva(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido, pois a proposta já está ativa");
    }

    @Override
    public void irParaNegociado(Proposta proposta) {
        proposta.mudarEstadoPara(new EstadoNegociado(), StatusProposta.NEGOCIADO);
    }

    @Override
    public void irParaFinalizado(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaCancelado(Proposta proposta) {
       proposta.mudarEstadoPara(new EstadoCancelado(), StatusProposta.CANCELADO);
    }

    @Override
    public boolean isPodeMudar() {
        return true;
    }

    @Override
    public StatusProposta getStatus() {
        return StatusProposta.ATIVA;
    }

}
