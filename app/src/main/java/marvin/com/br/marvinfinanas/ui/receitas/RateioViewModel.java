package marvin.com.br.marvinfinanas.ui.receitas;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class RateioViewModel extends ViewModel {
    // seu código aqui, por exemplo:
    private MutableLiveData<String> mText;

    public RateioViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Receitas");
    }

    public LiveData<String> getText() {
        return mText;
    }
}
