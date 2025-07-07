package marvin.com.br.marvinfinanas.ui.resultado;


import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class ResultadoViewModel extends ViewModel {

    // seu código aqui, por exemplo:
    private MutableLiveData<String> mText;

    public ResultadoViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Resultado");
    }
}
