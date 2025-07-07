package marvin.com.br.marvinfinanas.Adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import marvin.com.br.marvinfinanas.R;
import marvin.com.br.marvinfinanas.dao.AppDatabase;
import marvin.com.br.marvinfinanas.model.Despesa;

public class DespesaAdapter extends RecyclerView.Adapter<DespesaAdapter.ViewHolder> {

    private List<Despesa> lista;
    private Context context;
    private Activity activity;
    private OnDespesaAlteradaListener listener;
    private AppDatabase db;


    public DespesaAdapter(Activity activity,Context context, List<Despesa> lista,OnDespesaAlteradaListener listener,AppDatabase db) {
        this.context = context;
        this.lista = lista;
        this.activity = activity;
        this.listener = listener;
        this.db = db;

        if(lista == null){
            this.lista = new ArrayList();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDescricao, txtValor, txtStatus;
        ImageView btnDarBaixa, btnExcluir;

        public ViewHolder(View itemView) {
            super(itemView);
            txtDescricao = itemView.findViewById(R.id.txtDescricao);
            txtValor = itemView.findViewById(R.id.txtValor);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            btnDarBaixa = itemView.findViewById(R.id.btnDarBaixa);
            btnExcluir = itemView.findViewById(R.id.btnExcluir);
        }
    }

    @NonNull
    @Override
    public DespesaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_despesa, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {


        Despesa despesa = lista.get(position);

        holder.txtDescricao.setText(despesa.getDescricao());
        holder.txtValor.setText(String.format("R$ %.2f", despesa.getValor()));
        holder.txtStatus.setText(despesa.isPaga() ? "Pago" : "Pendente");
        holder.txtStatus.setTextColor(despesa.isPaga() ?
                Color.parseColor("#388E3C") : Color.parseColor("#D32F2F"));

        holder.btnDarBaixa.setEnabled(!despesa.isPaga());

        holder.btnDarBaixa.setOnClickListener(v -> {

            if(!despesa.isPaga()) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context)
                        .setTitle("Baixar despesa?")
                        .setIcon(R.drawable.ic_question)
                        .setPositiveButton("Baixar", (dialog, which) -> {

                            baixar_despesa(despesa);

                        })
                        .setNegativeButton("Não", null);
                builder.show();
            }else{
                Toast.makeText(activity, "despesa já foi paga", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnExcluir.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle("Excluir despesa?")
                    .setIcon(R.drawable.ic_atencao)
                    .setPositiveButton("Excluir", (dialog, which) -> {
                        excluir_despesa(despesa);
                    })
                    .setNegativeButton("Não", null);
            builder.show();
        });
    }

    public void baixar_despesa(Despesa d){

        new Thread(() -> {
            db.despesaDao().atualizarStatus(true,d.getId());
            activity.runOnUiThread(() -> {
                Toast.makeText(activity, "Despesa baixada", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onDespesaAlterada();
                }
            });
        }).start();

    }

    public void excluir_despesa(Despesa d) {
        new Thread(() -> {
            db.despesaDao().deletar(d);
            activity.runOnUiThread(() -> {
                Toast.makeText(activity, "Despesa excluída", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onDespesaAlterada();
                }
            });
        }).start();
    }

    public interface OnDespesaAlteradaListener {
        void onDespesaAlterada();
    }

    public String mes_por_extenso() {
        LocalDate hoje = LocalDate.now();
        return hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    public void setLista(List<Despesa> novaLista) {
        this.lista.clear();
        this.lista.addAll(novaLista);
        notifyDataSetChanged();
    }


    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void adicionarDespesa(Despesa despesa) {
        lista.add(despesa);
        notifyItemInserted(lista.size() - 1);
    }
}
