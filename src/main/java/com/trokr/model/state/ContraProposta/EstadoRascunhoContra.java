package com.trokr.model.state.ContraProposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoRascunhoContra implements EstadoContraProposta {

@Override 
    public void irParaRascunho(Proposta contraproposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido, pois a contraproposta já está em rascunho");
    }

    @Override
    public void irParaEmAnalise(Proposta contraproposta) {
        contraproposta.mudarEstadoPara(new EstadoEmAnalise(), StatusProposta.EM_ANALISE);
    }

    @Override
    public void irParaNegociado(Proposta contraproposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaFinalizado(Proposta contraproposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
    }

    @Override
    public void irParaRecusado(Proposta contraproposta) {
        throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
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
        return StatusProposta.RASCUNHO_CONTRA;
    }

}
