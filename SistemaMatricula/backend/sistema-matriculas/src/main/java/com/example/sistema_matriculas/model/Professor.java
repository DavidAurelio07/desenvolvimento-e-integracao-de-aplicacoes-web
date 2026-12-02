package com.example.sistema_matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
public class Professor extends Usuario {

    @Override
    public String getPapel() {
        return "PROFESSOR";
    }
}
