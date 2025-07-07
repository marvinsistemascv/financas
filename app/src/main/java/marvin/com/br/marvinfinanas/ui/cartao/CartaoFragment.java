package marvin.com.br.marvinfinanas.ui.cartao;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import marvin.com.br.marvinfinanas.Adapters.CartaoAdapter;
import marvin.com.br.marvinfinanas.Adapters.DespesaAdapter;
import marvin.com.br.marvinfinanas.MainActivity;
import marvin.com.br.marvinfinanas.R;
import marvin.com.br.marvinfinanas.dao.AppDatabase;
import marvin.com.br.marvinfinanas.databinding.FragmentCartaoBinding;
import marvin.com.br.marvinfinanas.databinding.FragmentDespesasBinding;
import marvin.com.br.marvinfinanas.model.Cartao;
import marvin.com.br.marvinfinanas.model.Despesa;
import marvin.com.br.marvinfinanas.uteis.MascaraMoeda;


public class CartaoFragment extends Fragment {

    private FragmentCartaoBinding binding;
    private List<Cartao> listaCartao = new ArrayList<>();
    private CartaoAdapter adapter;
    AppDatabase db;

    public CartaoFragment() {

    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentCartaoBinding.inflate(inflater, container, false);

        binding.btnAdicionarCartao.setOnClickListener(v -> mostrarDialog());

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            db = ((MainActivity) requireActivity()).db;
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao instanciar banco: " + e.getMessage());
        }

        listaCartao = new ArrayList<>();
        adapter = new CartaoAdapter(requireActivity(), requireContext(), listaCartao, () -> carregar_cartao(), db);

        binding.recyclerCartao.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerCartao.setAdapter(adapter);
        try {
            carregar_cartao(); // Agora sim está tudo pronto
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao instanciar banco: " + e.getMessage());
        }
    }

    private void carregar_cartao() {
        new Thread(() -> {
            List<Cartao> lista = db.cartaoDAO().pegar_cartao(mes_por_extenso());

            Double total_cartao = 0.0;

            for (Cartao d : lista) {
                total_cartao += d.getValor_parcela();
            }

            if (total_cartao < 0.0 || total_cartao == null) {
                total_cartao = 0.0;
            }

            Double finalTotal = total_cartao;

            requireActivity().runOnUiThread(() -> {
                adapter.setLista(lista); // método que substitui e atualiza o adapter

                ((AppCompatActivity) requireActivity())
                        .getSupportActionBar()
                        .setTitle("Fatura - R$ " + String.format("%.2f", finalTotal).replace(".", ",") + " - " + mes_por_extenso());
            });
        }).start();
    }

    private void mostrarDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        View viewInflated = LayoutInflater.from(getContext()).inflate(R.layout.dialog_novo_cartao, null);

        EditText inputDescricao = viewInflated.findViewById(R.id.txt_conta_cartao);
        EditText qtd_parcela = viewInflated.findViewById(R.id.txt_qtd_parcela_cartao);
        EditText qtd_pago = viewInflated.findViewById(R.id.txt_pagas);
        EditText inputValor = viewInflated.findViewById(R.id.txt_valor_parcela_cartao);


        Button btnAdicionar = viewInflated.findViewById(R.id.btnAdicionarCartao);
        Button btnCancelar = viewInflated.findViewById(R.id.btnCancelarCartao);

        inputValor.addTextChangedListener(new MascaraMoeda(inputValor));

        AlertDialog dialog = builder.setView(viewInflated).create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        btnAdicionar.setOnClickListener(v -> {

            String qtd_pgto = qtd_pago.getText().toString().trim();
            int qtd_parcelas_pagas = qtd_pgto.isEmpty() ? 0 : Integer.parseInt(qtd_pgto);

            Cartao c = new Cartao();
            String descricao = inputDescricao.getText().toString();
            Integer qtd_parcelas = Integer.parseInt(qtd_parcela.getText().toString());
            String valorStr = inputValor.getText().toString().replace(".", "").replace(",", ".");
            double valor = Double.parseDouble(valorStr);

            c.setDescricao(descricao);
            c.setValor_parcela(valor);
            c.setMes(mes_por_extenso());
            c.setQtd_pago(qtd_parcelas_pagas);
            c.setTotal_fatura(valor * qtd_parcelas);
            c.setQtd_parcelas(qtd_parcelas);
            c.setQtd_restante(qtd_parcelas - qtd_parcelas_pagas);
            c.setValor_restante(c.getTotal_fatura());
            gravar_conta_cartao(c);

            dialog.dismiss();
        });
    }

    public void gravar_conta_cartao(Cartao c){

        new Thread(() -> {

            db.cartaoDAO().inserir(c);

            Activity activity = getActivity();
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    carregar_cartao();
                    Toast.makeText(getContext(), "Conta inserida", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }


    public String mes_por_extenso() {
        LocalDate hoje = LocalDate.now();
        return hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}