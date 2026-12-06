package com.example.sistema_matriculas.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "periodos_matricula")
public class PeriodoMatricula {

    @Id
    private String id;

    @DBRef
    private Semestre semestre;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    /** Indica se o periodo ja foi encerrado pela secretaria (RN06). */
    private boolean encerrado = false;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Semestre getSemestre() { return semestre; }
    public void setSemestre(Semestre semestre) { this.semestre = semestre; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public boolean isEncerrado() { return encerrado; }
    public void setEncerrado(boolean encerrado) { this.encerrado = encerrado; }

    /**
     * RN04: o periodo esta aberto se ainda nao foi encerrado e hoje esta
     * entre a data de inicio e a data de fim (inclusive).
     */
    public boolean estaAberto() {
        LocalDate hoje = LocalDate.now();
        return !encerrado
                && dataInicio != null && dataFim != null
                && !hoje.isBefore(dataInicio)
                && !hoje.isAfter(dataFim);
    }

}
