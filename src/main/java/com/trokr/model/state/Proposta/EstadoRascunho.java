package com.trokr.model.state.Proposta;

import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoRascunho implements EstadoProposta {

    @Override
    public void irParaRascunho(Proposta proposta) {
        throw new IllegalStateException("Proposta já está em rascunho");
    }

    @Override
    public void irParaHomologacao(Proposta proposta) {
        proposta.mudarEstadoPara(new EstadoHomologacao(), StatusProposta.HOMOLOGACAO);
    }

    @Override
    public void irParaAtiva(Proposta proposta) {
        throw new IllegalStateException("Não permitido");
    }

    @Override
    public void irParaNegociado(Proposta proposta) {
        throw new IllegalStateException("Não permitido");
    }

    @Override
    public void irParaFinalizado(Proposta proposta) {
        throw new IllegalStateException("Não permitido");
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
        return StatusProposta.RASCUNHO;
    }
}