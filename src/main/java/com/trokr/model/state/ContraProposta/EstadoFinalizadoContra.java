package com.trokr.model.state.ContraProposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoFinalizadoContra implements EstadoContraProposta {

  @Override 
    public void irParaRascunho(Proposta contraproposta) {
          throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
     }
    
     @Override
     public void irParaEmAnalise(Proposta contraproposta) {
          throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
     }
    
     @Override
     public void irParaNegociado(Proposta contraproposta) {
          throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
     }
    
     @Override
     public void irParaFinalizado(Proposta contraproposta) {
          throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido, pois a contraproposta já está finalizada");
     }
    
     @Override
     public void irParaRecusado(Proposta contraproposta) {
          throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
     }
    
     @Override
     public void irParaCancelado(Proposta contraproposta) {
         throw new TransicaoInvalidaException("PROPOSTA_TRANSICAO_INVALIDA","Não permitido");
     }
         
     @Override
     public boolean isPodeMudar() {
          return false;
     }
    
     @Override
     public StatusProposta getStatus() {
          return StatusProposta.FINALIZADO_CONTRA;
     }

}