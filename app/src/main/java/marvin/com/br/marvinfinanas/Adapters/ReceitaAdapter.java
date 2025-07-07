package marvin.com.br.marvinfinanas.Adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import marvin.com.br.marvinfinanas.R;
import marvin.com.br.marvinfinanas.dao.AppDatabase;
import marvin.com.br.marvinfinanas.model.Receita;

public class ReceitaAdapter extends RecyclerView.Adapter<ReceitaAdapter.ViewHolder> {

    private List<Receita> lista;
    private Context context;
    private ReceitaAdapter.OnReceitaAlteradaListener listener;
    private AppDatabase db;
    private Activity activity;

    public ReceitaAdapter(Activity activity, Context context, List<Receita> lista, OnReceitaAlteradaListener listener, AppDatabase db) {
        this.context = context;
        this.activity = activity;
        this.listener = listener;
        this.lista = lista;
        this.db = db;
        if (lista == null) {
            this.lista = new ArrayList();
        }
    }

    public void setLista(List<Receita> novaLista) {
        this.lista.clear();
        this.lista.addAll(novaLista);
        notifyDataSetChanged();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDescricao, txtValor;
        ImageView btnExcluir;

        public ViewHolder(View itemView) {
            super(itemView);
            txtDescricao = itemView.findViewById(R.id.txt_descricao_receita);
            txtValor = itemView.findViewById(R.id.txt_valor_receita);
            btnExcluir = itemView.findViewById(R.id.btnExcluirReceita);
        }
    }

    @NonNull
    @Override
    public ReceitaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receita, parent, false);
        return new ReceitaAdapter.ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceitaAdapter.ViewHolder holder, int position) {


        Receita receita = lista.get(position);

        holder.txtDescricao.setText(receita.getDescricao());
        holder.txtValor.setText(String.format("R$ %.2f", receita.getValor()));

        holder.btnExcluir.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle("Excluir receita?")
                    .setIcon(R.drawable.ic_atencao)
                    .setPositiveButton("Excluir", (dialog, which) -> {
                        excluir_receita(receita);
                    })
                    .setNegativeButton("Não", null);
            builder.show();
        });
    }

    private void excluir_receita(Receita receita) {
        new Thread(() -> {
            db.receitaDAO().deletar(receita);
            activity.runOnUiThread(() -> {
                Toast.makeText(activity, "Receita excluída", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onReceitaAlterada();
                }
            });
        }).start();
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public interface OnReceitaAlteradaListener {
        void onReceitaAlterada();
    }
}
