package marvin.com.br.marvinfinanas.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

import lombok.Data;

@Entity(tableName = "cartao")
@Data
public class Cartao {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String descricao;
    public String mes;
    public Double valor_parcela;
    public Double valor_restante;
    public Integer qtd_parcelas;
    public Integer qtd_pago;
    public Integer qtd_restante;
    public Double total_fatura;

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

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public Double getValor_parcela() {
        return valor_parcela;
    }

    public void setValor_parcela(Double valor_parcela) {
        this.valor_parcela = valor_parcela;
    }

    public Double getValor_restante() {
        return valor_restante;
    }

    public void setValor_restante(Double valor_restante) {
        this.valor_restante = valor_restante;
    }

    public Integer getQtd_parcelas() {
        return qtd_parcelas;
    }

    public void setQtd_parcelas(Integer qtd_parcelas) {
        this.qtd_parcelas = qtd_parcelas;
    }

    public Integer getQtd_pago() {
        return qtd_pago;
    }

    public void setQtd_pago(Integer qtd_pago) {
        this.qtd_pago = qtd_pago;
    }

    public Integer getQtd_restante() {
        return qtd_restante;
    }

    public void setQtd_restante(Integer qtd_restante) {
        this.qtd_restante = qtd_restante;
    }

    public Double getTotal_fatura() {
        return total_fatura;
    }

    public void setTotal_fatura(Double total_fatura) {
        this.total_fatura = total_fatura;
    }
}
