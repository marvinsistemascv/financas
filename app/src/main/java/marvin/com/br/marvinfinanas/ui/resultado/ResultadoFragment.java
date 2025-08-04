package marvin.com.br.marvinfinanas.ui.resultado;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import marvin.com.br.marvinfinanas.databinding.FragmentResultadoBinding;


public class ResultadoFragment extends Fragment {

    private ResultadoViewModel resultadoViewModel;
    private FragmentResultadoBinding binding;

    public ResultadoFragment() {

    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentResultadoBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
