package marvin.com.br.marvinfinanas.uteis;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.text.NumberFormat;
import java.util.Locale;

public class MascaraMoeda implements TextWatcher {

    private final EditText editText;
    private String current = "";

    public MascaraMoeda(EditText editText) {
        this.editText = editText;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) { }

    @Override
    public void afterTextChanged(Editable s) {
        if (!s.toString().equals(current)) {
            editText.removeTextChangedListener(this);

            String cleanString = s.toString().replaceAll("[R$,.\\s]", "");

            try {
                double parsed = Double.parseDouble(cleanString) / 100;
                Locale ptBr = new Locale("pt", "BR");
                NumberFormat format = NumberFormat.getNumberInstance(ptBr);
                format.setMinimumFractionDigits(2);
                format.setMaximumFractionDigits(2);

                current = format.format(parsed);
                editText.setText(current);
                editText.setSelection(current.length());
            } catch (Exception e) {
                // fallback
                current = "";
                editText.setText("");
            }

            editText.addTextChangedListener(this);
        }
    }
}