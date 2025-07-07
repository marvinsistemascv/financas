package marvin.com.br.marvinfinanas.ui.despesas;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class DespesasViewModel extends ViewModel {

    private MutableLiveData<String> mText;

    public DespesasViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Despesas");
    }

    public LiveData<String> getText() {
        return mText;
    }
}