package marvin.com.br.marvinfinanas.ui.despesas;

import android.app.Activity;
import android.content.Context;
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
import androidx.room.Room;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import marvin.com.br.marvinfinanas.Adapters.DespesaAdapter;
import marvin.com.br.marvinfinanas.MainActivity;
import marvin.com.br.marvinfinanas.R;
import marvin.com.br.marvinfinanas.dao.AppDatabase;
import marvin.com.br.marvinfinanas.databinding.FragmentDespesasBinding;
import marvin.com.br.marvinfinanas.model.Despesa;
import marvin.com.br.marvinfinanas.repository.DespesaCallback;
import marvin.com.br.marvinfinanas.uteis.MascaraMoeda;

public class DespesasFragment extends Fragment {

    private FragmentDespesasBinding binding;
    private List<Despesa> listaDespesas = new ArrayList<>();
    private DespesaAdapter adapter;

    AppDatabase db;

    public DespesasFragment() {
        // construtor público e vazio obrigatório para Navigation
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentDespesasBinding.inflate(inflater, container, false);

        binding.btnAdicionar.setOnClickListener(v -> mostrarDialog());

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

        listaDespesas = new ArrayList<>();
        adapter = new DespesaAdapter(requireActivity(), requireContext(), listaDespesas, () -> carregar_despesas(), db);

        binding.recyclerDespesas.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerDespesas.setAdapter(adapter);
        try {
           carregar_despesas(); // Agora sim está tudo pronto
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao instanciar banco: " + e.getMessage());
        }
    }


    private void mostrarDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        View viewInflated = LayoutInflater.from(getContext()).inflate(R.layout.dialog_nova_despesa, null);

        EditText inputDescricao = viewInflated.findViewById(R.id.inputDescricao);
        EditText inputValor = viewInflated.findViewById(R.id.inputValor);
        CheckBox checkBoxRepete = viewInflated.findViewById(R.id.checkboxRepete);
        Button btnAdicionar = viewInflated.findViewById(R.id.btnAdicionar);
        Button btnCancelar = viewInflated.findViewById(R.id.btnCancelar);

        inputValor.addTextChangedListener(new MascaraMoeda(inputValor));

        AlertDialog dialog = builder.setView(viewInflated).create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        btnAdicionar.setOnClickListener(v -> {
            Despesa d = new Despesa();
            String descricao = inputDescricao.getText().toString();
            String valorStr = inputValor.getText().toString().replace(".", "").replace(",", ".");
            double valor = Double.parseDouble(valorStr);
            boolean repete = checkBoxRepete.isChecked();

            d.setDescricao(descricao);
            d.setValor(valor);
            d.setPaga(false);
            d.setRepete(repete);
            d.setMes(mes_por_extenso());
            gravar_nova_despesa(d);

            dialog.dismiss();
        });
    }

    public String mes_por_extenso() {
        LocalDate hoje = LocalDate.now();
        return hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    private void gravar_nova_despesa(Despesa d) {

        new Thread(() -> {

            db.despesaDao().inserir(d);

            Activity activity = getActivity();
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    carregar_despesas();
                    Toast.makeText(getContext(), "Despesa salva", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void carregar_despesas() {
        new Thread(() -> {
            List<Despesa> lista = db.despesaDao().listarDespesas(mes_por_extenso());

            Double total_despesas = 0.0;

            for (Despesa d : lista) {
                total_despesas += d.getValor();
            }

            if (total_despesas < 0.0 || total_despesas == null) {
                total_despesas = 0.0;
            }

            Double finalTotal_despesas = total_despesas;

            requireActivity().runOnUiThread(() -> {
                adapter.setLista(lista); // método que substitui e atualiza o adapter

                ((AppCompatActivity) requireActivity())
                        .getSupportActionBar()
                        .setTitle("Despesas - R$ " + String.format("%.2f", finalTotal_despesas).replace(".", ",") + " - " + mes_por_extenso());
            });
        }).start();
    }

    private int parseIntSafe(EditText editText) {
        String valor = editText.getText().toString().trim();
        return valor.isEmpty() ? 0 : Integer.parseInt(valor);
    }

    private double parseDoubleSafe(EditText editText) {
        String valor = editText.getText().toString().trim()
                .replaceAll("\\.", "")
                .replace(",", ".");
        return valor.isEmpty() ? 0.0 : Double.parseDouble(valor);
    }
}
