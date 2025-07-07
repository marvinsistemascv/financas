package marvin.com.br.marvinfinanas.model;


import androidx.room.Entity;
import androidx.room.PrimaryKey;
import lombok.Data;

@Entity(tableName = "rateio")
@Data
public class Rateio {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String mes;
    public String sit;
    public Double total_pagar;
    public Double tot_p1;
    public Double tot_p2;
    public Integer percent_p1;
    public Integer percent_p2;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public String getSit() {
        return sit;
    }

    public void setSit(String sit) {
        this.sit = sit;
    }

    public Double getTotal_pagar() {
        return total_pagar;
    }

    public void setTotal_pagar(Double total_pagar) {
        this.total_pagar = total_pagar;
    }

    public Double getTot_p1() {
        return tot_p1;
    }

    public void setTot_p1(Double tot_p1) {
        this.tot_p1 = tot_p1;
    }

    public Double getTot_p2() {
        return tot_p2;
    }

    public void setTot_p2(Double tot_p2) {
        this.tot_p2 = tot_p2;
    }

    public Integer getPercent_p1() {
        return percent_p1;
    }

    public void setPercent_p1(Integer percent_p1) {
        this.percent_p1 = percent_p1;
    }

    public Integer getPercent_p2() {
        return percent_p2;
    }

    public void setPercent_p2(Integer percent_p2) {
        this.percent_p2 = percent_p2;
    }
}
