package com.example.sistema_matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
public class Secretaria extends Usuario {

    @Override
    public String getPapel() {
        return "SECRETARIA";
    }
}
