package com.trokr.model.state.ContraProposta;

import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;

public class EstadoNegociadoContra implements EstadoContraProposta {

   @Override 
    public void irParaRascunho(Proposta contraproposta) {
          throw new IllegalStateException("Não permitido");
     }
    
     @Override
     public void irParaEmAnalise(Proposta contraproposta) {
          throw new IllegalStateException("Não permitido");
     }
    
     @Override
     public void irParaNegociado(Proposta contraproposta) {
          throw new IllegalStateException("Não permitido, pois a contraproposta já está em negociado");
     }
    
     @Override
     public void irParaFinalizado(Proposta contraproposta) {
          contraproposta.mudarEstadoPara(new EstadoFinalizadoContra(), StatusProposta.FINALIZADO_CONTRA);
     }
    
     @Override
     public void irParaRecusado(Proposta contraproposta) {
          contraproposta.mudarEstadoPara(new EstadoRecusado(), StatusProposta.RECUSADO);
     }
    
     @Override
     public void irParaCancelado(Proposta contraproposta) {
         throw new IllegalStateException("Não permitido");
     }
         
     @Override
     public boolean isPodeMudar() {
          return true;
     }
    
     @Override
     public StatusProposta getStatus() {
          return StatusProposta.NEGOCIADO_CONTRA;
     }

}