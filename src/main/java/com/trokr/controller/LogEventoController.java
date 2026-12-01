package com.trokr.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trokr.model.LogEvento;
import com.trokr.service.LogEventoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag (name = "Logs de Eventos", description =
"Consulta de logs de eventos do sistema")
@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
public class LogEventoController {

    private final LogEventoService service;

    @Operation (summary = "Listar todos os logs de eventos", description =
     "Retorna uma lista de todos os logs de eventos registrados no sistema.")
    @GetMapping
    public List<LogEvento> listar() {
        return service.listar();
    }
}