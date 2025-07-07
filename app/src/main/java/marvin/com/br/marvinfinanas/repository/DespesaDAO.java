package marvin.com.br.marvinfinanas.repository;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
import marvin.com.br.marvinfinanas.model.Despesa;

@Dao
public interface DespesaDAO {

    @Insert
    void inserir(Despesa d);

    @Delete
    void deletar(Despesa d);

    @Update
    void atualizar(Despesa d);

    @Query("SELECT * FROM despesa WHERE mes = :mes")
    List<Despesa> listarDespesas(String mes);

    @Query("UPDATE despesa SET paga = :novoStatus WHERE id = :id")
    void atualizarStatus(boolean novoStatus, int id);
}
