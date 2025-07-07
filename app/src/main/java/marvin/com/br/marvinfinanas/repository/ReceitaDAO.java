package marvin.com.br.marvinfinanas.repository;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;
import marvin.com.br.marvinfinanas.model.Receita;

@Dao
public interface ReceitaDAO {

    @Insert
    void inserir(Receita r);

    @Delete
    void deletar(Receita r);

    @Query("SELECT * FROM receita WHERE mes = :mes")
    List<Receita> listarReceitas(String mes);


}
