package marvin.com.br.marvinfinanas.repository;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import marvin.com.br.marvinfinanas.model.Rateio;

@Dao
public interface RateioDAO {

    @Insert
    void inserir(Rateio r);

    @Delete
    void deletar(Rateio r);

    @Query("SELECT * FROM rateio WHERE mes = :mes")
    Rateio pegar_rateio(String mes);

    @Query("UPDATE rateio SET sit = :novoStatus WHERE id = :id")
    void atualizarStatus(boolean novoStatus, int id);
}
