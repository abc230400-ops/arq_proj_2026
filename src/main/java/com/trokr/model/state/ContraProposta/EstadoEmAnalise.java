package com.trokr.model.state.ContraProposta;

import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoEmAnalise implements EstadoContraProposta {

    @Override
    public void irParaRascunho(Proposta contraproposta) {
        throw new IllegalStateException("Não permitido");
    }

    @Override
    public void irParaEmAnalise(Proposta contraproposta) {
        throw new IllegalStateException("Não permitido, pois a contraproposta já está em análise");
    }

    @Override
    public void irParaNegociado(Proposta contraproposta) {
        contraproposta.mudarEstadoPara(new EstadoNegociadoContra(), StatusProposta.NEGOCIADO_CONTRA);
    }

    @Override
    public void irParaFinalizado(Proposta contraproposta) {
        throw new IllegalStateException("Não permitido");
    }

    @Override
    public void irParaRecusado(Proposta contraproposta) {
        contraproposta.mudarEstadoPara(new EstadoRecusado(), StatusProposta.RECUSADO);
    }

    @Override
    public void irParaCancelado(Proposta contraproposta) {
        contraproposta.mudarEstadoPara(new EstadoCanceladoContra(), StatusProposta.CANCELADO_CONTRA);
    }

    @Override
    public boolean isPodeMudar() {
        return true;
    }

    @Override
    public StatusProposta getStatus() {
        return StatusProposta.EM_ANALISE;
    }

}