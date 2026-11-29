package com.trokr.model.state.Proposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoHomologacao implements EstadoProposta {

    @Override
    public void irParaRascunho(Proposta proposta) {
        proposta.mudarEstadoPara(new EstadoRascunho(), StatusProposta.RASCUNHO);
    }

    @Override
    public void irParaHomologacao(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido, pois a proposta já está em homologação");
    }

    @Override
    public void irParaAtiva(Proposta proposta) {
        proposta.mudarEstadoPara(new EstadoAtiva(), StatusProposta.ATIVA);
    }

    @Override
    public void irParaNegociado(Proposta proposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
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
        return StatusProposta.HOMOLOGACAO;
    }

}
