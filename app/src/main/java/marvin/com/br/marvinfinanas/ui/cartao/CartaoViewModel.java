package marvin.com.br.marvinfinanas.ui.cartao;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CartaoViewModel extends ViewModel {

    private MutableLiveData<String> mText;

    public CartaoViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Cartão");
    }

    public LiveData<String> getText() {
        return mText;
    }
}