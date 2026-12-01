package com.trokr.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.trokr.adapter.RegistroDeEventos;
import com.trokr.model.LogEvento;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogEventoService {

    private final RegistroDeEventos registro;

    public void registrar(LogEvento evento) {
        registro.registrar(evento);
    }

    public List<LogEvento> listar() {
        return registro.buscarTodos();
    }

    public void registrarEvento(String tipo, String nivel, String origem, Map<String, Object> payload) {
        registrar(LogEvento.builder()
                .tipo(tipo)
                .nivel(nivel)
                .origem(origem)
                .payload(payload)
                .timestamp(LocalDateTime.now())
                .build());
    }

}