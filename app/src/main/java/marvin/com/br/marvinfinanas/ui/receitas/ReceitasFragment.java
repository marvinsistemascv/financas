package marvin.com.br.marvinfinanas.ui.receitas;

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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import marvin.com.br.marvinfinanas.Adapters.DespesaAdapter;
import marvin.com.br.marvinfinanas.Adapters.ReceitaAdapter;
import marvin.com.br.marvinfinanas.MainActivity;
import marvin.com.br.marvinfinanas.R;
import marvin.com.br.marvinfinanas.dao.AppDatabase;
import marvin.com.br.marvinfinanas.databinding.FragmentReceitasBinding;
import marvin.com.br.marvinfinanas.model.Despesa;
import marvin.com.br.marvinfinanas.model.Receita;
import marvin.com.br.marvinfinanas.uteis.MascaraMoeda;


public class ReceitasFragment extends Fragment {

    private FragmentReceitasBinding binding;
    AppDatabase db;
    private List<Receita> listaReceitas = new ArrayList<>();
    private ReceitaAdapter adapter;

    public ReceitasFragment() {

    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentReceitasBinding.inflate(inflater, container, false);

        binding.btnAdicionarReceita.setOnClickListener(v -> mostrarDialog());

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

        listaReceitas = new ArrayList<>();
        adapter = new ReceitaAdapter(requireActivity(),requireContext(), listaReceitas, () -> carregar_receitas(), db);

        binding.recyclerReceitas.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerReceitas.setAdapter(adapter);
        try {
            carregar_receitas(); // Agora sim está tudo pronto
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao instanciar banco: " + e.getMessage());
        }
    }

    public void carregar_receitas(){

        new Thread(() -> {
            List<Receita> lista = db.receitaDAO().listarReceitas(mes_por_extenso());

            Double total_receitas = 0.0;

            for (Receita d : lista) {
                total_receitas += d.getValor();
            }

            if (total_receitas < 0.0 || total_receitas == null) {
                total_receitas = 0.0;
            }

            Double finalTotal_despesas = total_receitas;

            requireActivity().runOnUiThread(() -> {
                adapter.setLista(lista); // método que substitui e atualiza o adapter

                ((AppCompatActivity) requireActivity())
                        .getSupportActionBar()
                        .setTitle("Receitas - R$ " + String.format("%.2f", finalTotal_despesas).replace(".", ",") + " - " + mes_por_extenso());
            });
        }).start();

    }

    private void mostrarDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        View viewInflated = LayoutInflater.from(getContext()).inflate(R.layout.dialog_nova_receita, null);

        EditText inputDescricao = viewInflated.findViewById(R.id.txt_descricao_nova_receita);
        EditText inputValor = viewInflated.findViewById(R.id.txt_valor_nova_receita);
        Button btnAdicionar = viewInflated.findViewById(R.id.btnAdicionarNovaReceita);
        Button btnCancelar = viewInflated.findViewById(R.id.btnCancelarNovaReceita);

        inputValor.addTextChangedListener(new MascaraMoeda(inputValor));

        AlertDialog dialog = builder.setView(viewInflated).create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        btnAdicionar.setOnClickListener(v -> {
            Receita r = new Receita();
            String descricao = inputDescricao.getText().toString();
            String valorStr = inputValor.getText().toString().replace(".", "").replace(",", ".");
            double valor = Double.parseDouble(valorStr);

            r.setDescricao(descricao);
            r.setValor(valor);
            r.setData_ent(data_atual());
            r.setMes(mes_por_extenso());
            gravar_nova_receita(r);

            dialog.dismiss();
        });
    }

    public void gravar_nova_receita(Receita r){
        new Thread(() -> {

            db.receitaDAO().inserir(r);

            Activity activity = getActivity();
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    carregar_receitas();
                    Toast.makeText(getContext(), "Receita salva", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    public String mes_por_extenso() {
        LocalDate hoje = LocalDate.now();
        return hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    public static String data_atual() {
        String data;
        Date dataSistema = new Date();
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        data = formato.format(dataSistema);
        return data;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}