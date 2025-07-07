package marvin.com.br.marvinfinanas.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import lombok.Data;

@Entity(tableName = "despesa")
@Data
public class Despesa {

    @PrimaryKey(autoGenerate = true)
    public int id;
    private String descricao;
    private String mes;
    private double valor;
    private boolean paga;
    private boolean repete;

    @Ignore
    public Despesa(String descricao, double valor) {
        this.descricao = descricao;
        this.valor = valor;
        this.paga = false;
    }

    public Despesa() {

    }

    public boolean isRepete() {
        return repete;
    }

    public void setRepete(boolean repete) {
        this.repete = repete;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public boolean isPaga() { return paga; }

    public void setPaga(boolean paga) {
        this.paga = paga;
    }
}
