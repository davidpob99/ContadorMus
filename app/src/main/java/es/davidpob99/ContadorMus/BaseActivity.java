/*
 * Copyright (c) 2026 David Población.
 *
 * This file is part of ContadorMus.
 *
 * ContadorMus is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * ContadorMus is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with ContadorMus.  If not, see <https://www.gnu.org/licenses/>.
 */

package es.davidpob99.ContadorMus;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Desde Android 16 (API 36) es obligatorio dibujar de borde a borde. Esta clase reserva el espacio
 * de las barras del sistema, el recorte de pantalla y el teclado para que no tapen el contenido.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        int color = ContextCompat.getColor(this, R.color.colorPrimaryDark);
        EdgeToEdge.enable(this, SystemBarStyle.dark(color), SystemBarStyle.dark(color));
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        // El fondo de la ventana se ve tras las barras del sistema; el contenido lleva el suyo
        getWindow().setBackgroundDrawableResource(R.color.colorPrimaryDark);
        View contenido = findViewById(android.R.id.content);
        contenido.setBackgroundResource(R.color.fondo);
        // Con la ActionBar del tema, AppCompat comunica su altura como inset superior del contenido
        ViewCompat.setOnApplyWindowInsetsListener(contenido, (v, insets) -> {
            Insets i = insets.getSystemWindowInsets();
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        View raiz = ((ViewGroup) getWindow().getDecorView()).getChildAt(0);
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets i = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
