package marvin.com.br.marvinfinanas.repository;

import java.util.List;

import marvin.com.br.marvinfinanas.model.Despesa;

public interface DespesaCallback {
    void onDespesasCarregadas(List<Despesa> lista);
}