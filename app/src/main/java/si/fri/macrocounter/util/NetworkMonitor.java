package si.fri.macrocounter.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * Zaznava povezave prek {@link ConnectivityManager}: vrstica »Ni povezave« (NFR-09)
 * in preverjanje pred oddajo naročila (US-08).
 */
public final class NetworkMonitor {

    private static NetworkMonitor instance;

    private final ConnectivityManager connectivityManager;
    private final MutableLiveData<Boolean> online = new MutableLiveData<>();

    public static synchronized NetworkMonitor get(Context context) {
        if (instance == null) {
            instance = new NetworkMonitor(context.getApplicationContext());
        }
        return instance;
    }

    private NetworkMonitor(Context appContext) {
        connectivityManager = appContext.getSystemService(ConnectivityManager.class);
        online.postValue(isOnline());
        connectivityManager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                online.postValue(true);
            }

            @Override
            public void onLost(@NonNull Network network) {
                online.postValue(isOnline());
            }
        });
    }

    /** Trenutno stanje povezave. */
    public boolean isOnline() {
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return false;
        }
        NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    public LiveData<Boolean> online() {
        return online;
    }
}
