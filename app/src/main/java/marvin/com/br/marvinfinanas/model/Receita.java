package marvin.com.br.marvinfinanas.model;


import androidx.room.Entity;
import androidx.room.PrimaryKey;
import lombok.Data;

@Entity(tableName = "receita")
@Data
public class Receita {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String descricao;
    public Double valor;
    public String data_ent;
    public String mes;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public String getData_ent() {
        return data_ent;
    }

    public void setData_ent(String data_ent) {
        this.data_ent = data_ent;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }
}
