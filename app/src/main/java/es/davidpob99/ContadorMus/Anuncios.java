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

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Consentimiento (UMP) e inicio de AdMob. No se debe pedir ningún anuncio si
 * {@link #sePuedenPedir(Context)} es falso.
 */
final class Anuncios {
    private static final String TAG = "Anuncios";
    private static final AtomicBoolean iniciado = new AtomicBoolean(false);

    private Anuncios() {
    }

    /**
     * Actualiza el consentimiento y muestra el formulario si hace falta. Llamar en cada arranque.
     */
    static void pedirConsentimiento(Activity activity, Runnable alTerminar) {
        ConsentInformation info = UserMessagingPlatform.getConsentInformation(activity);
        info.requestConsentInfoUpdate(activity, new ConsentRequestParameters.Builder().build(),
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, error -> {
                    if (error != null) Log.w(TAG, error.getMessage());
                    iniciar(activity);
                    alTerminar.run();
                }),
                error -> {
                    Log.w(TAG, error.getMessage());
                    iniciar(activity);
                    alTerminar.run();
                });
        // El consentimiento de una sesión anterior permite empezar ya
        iniciar(activity);
    }

    static boolean sePuedenPedir(Context context) {
        return UserMessagingPlatform.getConsentInformation(context).canRequestAds();
    }

    static boolean opcionesNecesarias(Context context) {
        return UserMessagingPlatform.getConsentInformation(context).getPrivacyOptionsRequirementStatus()
                == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
    }

    static void mostrarOpciones(Activity activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, error -> {
            if (error != null) Log.w(TAG, error.getMessage());
            iniciar(activity);
        });
    }

    static void cargarBanner(AdView adView) {
        if (sePuedenPedir(adView.getContext())) adView.loadAd(new AdRequest.Builder().build());
    }

    private static void iniciar(Context context) {
        if (!sePuedenPedir(context) || iniciado.getAndSet(true)) return;
        Context app = context.getApplicationContext();
        new Thread(() -> MobileAds.initialize(app, estado -> {
        })).start();
    }
}
