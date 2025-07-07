package marvin.com.br.marvinfinanas.dao;

import android.content.Context;

import androidx.room.*;

import marvin.com.br.marvinfinanas.model.Cartao;
import marvin.com.br.marvinfinanas.model.Despesa;
import marvin.com.br.marvinfinanas.model.Rateio;
import marvin.com.br.marvinfinanas.model.Receita;
import marvin.com.br.marvinfinanas.repository.CartaoDAO;
import marvin.com.br.marvinfinanas.repository.DespesaDAO;
import marvin.com.br.marvinfinanas.repository.RateioDAO;
import marvin.com.br.marvinfinanas.repository.ReceitaDAO;

@Database(entities = {Despesa.class, Receita.class, Rateio.class, Cartao.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Contexto passado para AppDatabase é null!");
        }

        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "despesas.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }


    public abstract DespesaDAO despesaDao();

    public abstract ReceitaDAO receitaDAO();

    public abstract CartaoDAO cartaoDAO();

    public abstract RateioDAO rateioDAO();

}