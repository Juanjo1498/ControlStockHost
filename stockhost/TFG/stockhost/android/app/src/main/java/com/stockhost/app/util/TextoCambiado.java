package com.stockhost.app.util;

import android.text.Editable;
import android.text.TextWatcher;

/** TextWatcher simplificado: solo hay que implementar alCambiar(). */
public abstract class TextoCambiado implements TextWatcher {

    public abstract void alCambiar(String texto);

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        alCambiar(s.toString());
    }
}
