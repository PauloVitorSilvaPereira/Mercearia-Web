package com.mercearia.controller;
import java.sql.SQLException;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ErrosController {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> regra(IllegalArgumentException e) { return resposta(400,e.getMessage()); }
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String,String>> naoEncontrado(NoSuchElementException e) { return resposta(404,e.getMessage()); }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,String>> status(ResponseStatusException e) { return resposta(e.getStatusCode().value(),e.getReason()); }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String,String>> json(HttpMessageNotReadableException e) { return resposta(400,"Dados enviados em formato inválido."); }
    @ExceptionHandler(SQLException.class)
    public ResponseEntity<Map<String,String>> banco(SQLException e) {
        if(e.getSQLState()!=null && e.getSQLState().startsWith("23")) return resposta(409,"Registro duplicado ou vinculado a outros dados.");
        if(e.getSQLState()!=null && e.getSQLState().startsWith("22")) return resposta(400,"Valor fora dos limites do banco.");
        return resposta(500,"Falha de acesso ao banco. Verifique o MySQL e a configuração.");
    }
    private ResponseEntity<Map<String,String>> resposta(int status,String msg) { return ResponseEntity.status(status).body(Map.of("mensagem",msg==null?"Erro na operação.":msg)); }
}
