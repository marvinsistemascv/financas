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

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import marvin.com.br.marvinfinanas.R;
import marvin.com.br.marvinfinanas.dao.AppDatabase;
import marvin.com.br.marvinfinanas.model.Cartao;


public class CartaoAdapter extends RecyclerView.Adapter<CartaoAdapter.ViewHolder> {

    private List<Cartao> lista;
    private Context context;
    private CartaoAdapter.OnCartaoAlteradaListener listener;
    private AppDatabase db;
    private Activity activity;

    public CartaoAdapter(Activity activity, Context context, List<Cartao> lista, CartaoAdapter.OnCartaoAlteradaListener listener, AppDatabase db) {

        this.context = context;
        this.activity = activity;
        this.listener = listener;
        this.lista = lista;
        this.db = db;
        if (lista == null) {
            this.lista = new ArrayList();
        }
    }

    @NonNull
    @Override
    public CartaoAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cartao, parent, false);
        return new CartaoAdapter.ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CartaoAdapter.ViewHolder holder, int position) {


        Cartao cartao = lista.get(position);

        holder.txtDescricao.setText(cartao.getDescricao()+" "+cartao.getQtd_pago()+" de "+cartao.getQtd_restante());
        holder.txtValorParcela.setText(String.format("R$ %.2f", cartao.getValor_parcela()));
        holder.txtQtdRestante.setText("restam:" + cartao.getQtd_restante().toString());
        holder.txtQtdPago.setText("pago:" + cartao.getQtd_pago().toString());
        holder.txtQtdParcela.setText("qtd:" + cartao.getQtd_parcelas().toString());
        holder.txtTotal.setText(String.format("R$ %.2f", cartao.getTotal_fatura()));


        holder.btnExcluir.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle("Excluir conta?")
                    .setIcon(R.drawable.ic_atencao)
                    .setPositiveButton("Excluir", (dialog, which) -> {
                        excluir_conta(cartao);
                    })
                    .setNegativeButton("Não", null);
            builder.show();
        });

        holder.getBtnPagarParcela.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle("Pagou a parcela?")
                    .setIcon(R.drawable.ic_atencao)
                    .setPositiveButton("Paguei", (dialog, which) -> {
                        pagar_conta(cartao);
                    })
                    .setNegativeButton("Não", null);
            builder.show();
        });
    }

    public void pagar_conta(Cartao c) {
        // Atualiza a conta atual
        c.setQtd_restante(c.getQtd_restante() - 1);
        c.setQtd_pago(c.getQtd_pago() + 1);
        c.setValor_restante(c.getValor_restante() - c.getValor_parcela());

        // Criar nova parcela se ainda restam
        Cartao novaParcela = null;
        if (c.getQtd_restante() > 0) {
            novaParcela = new Cartao();
            novaParcela.setDescricao(c.getDescricao());
            novaParcela.setQtd_restante(1);
            novaParcela.setQtd_pago(0);
            novaParcela.setValor_parcela(c.getValor_parcela());
            novaParcela.setValor_restante(c.getValor_parcela());
            novaParcela.setMes(proximoMesPorExtenso());
        }

        Cartao finalNovaParcela = novaParcela; // precisa ser final pra usar na thread

        new Thread(() -> {
            db.cartaoDAO().atualizar(c); // atualiza a conta atual

            if (finalNovaParcela != null) {
                db.cartaoDAO().inserir(finalNovaParcela); // grava a nova parcela do próximo mês
            }

            activity.runOnUiThread(() -> {
                Toast.makeText(activity, "Parcela paga", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onCartaoAlterada();
                }
            });
        }).start();
    }


    public String proximoMesPorExtenso() {
        LocalDate hoje = LocalDate.now();
        LocalDate proximoMes = hoje.plusMonths(1);
        return proximoMes.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }


    public void excluir_conta(Cartao cartao) {

        new Thread(() -> {
            db.cartaoDAO().deletar(cartao);
            activity.runOnUiThread(() -> {
                Toast.makeText(activity, "Conta excluída", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onCartaoAlterada();
                }
            });
        }).start();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDescricao, txtQtdParcela, txtQtdPago, txtQtdRestante, txtValorParcela, txtTotal;
        ImageView btnExcluir, getBtnPagarParcela;

        public ViewHolder(View itemView) {
            super(itemView);

            txtDescricao = itemView.findViewById(R.id.txtDescricaoCartao);
            txtQtdParcela = itemView.findViewById(R.id.txt_qtd_parcelas);
            txtQtdPago = itemView.findViewById(R.id.txt_qtd_pago);
            txtQtdRestante = itemView.findViewById(R.id.txt_qtd_restante);
            txtValorParcela = itemView.findViewById(R.id.txt_valor_parcela);
            txtTotal = itemView.findViewById(R.id.txt_total_conta_cartao);

            btnExcluir = itemView.findViewById(R.id.btnExcluirCartao);
            getBtnPagarParcela = itemView.findViewById(R.id.btnPagarParcela);
        }
    }

    public void setLista(List<Cartao> novaLista) {
        this.lista.clear();
        this.lista.addAll(novaLista);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public interface OnCartaoAlteradaListener {
        void onCartaoAlterada();
    }
}
