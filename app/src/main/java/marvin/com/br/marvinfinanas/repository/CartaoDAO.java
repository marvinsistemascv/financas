package marvin.com.br.marvinfinanas.repository;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import marvin.com.br.marvinfinanas.model.Cartao;
import marvin.com.br.marvinfinanas.model.Despesa;

@Dao
public interface CartaoDAO {

    @Insert
    void inserir(Cartao c);

    @Delete
    void deletar(Cartao c);

    @Update
    void atualizar(Cartao c);

    @Query("SELECT * FROM cartao WHERE mes = :mes")
    List<Cartao> pegar_cartao(String mes);

}
