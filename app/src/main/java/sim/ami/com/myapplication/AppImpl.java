package sim.ami.com.myapplication;

import android.app.Application;

import com.google.firebase.analytics.FirebaseAnalytics;

/**
 * Application class for initializing Firebase Analytics.
 */
public class AppImpl extends Application {

    /** Singleton for Firebase Analytics */
    private static FirebaseAnalytics firebaseAnalytics;

    /**
     * Access the global Firebase Analytics instance
     */
    public static FirebaseAnalytics analytics() {
        return firebaseAnalytics;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        initFirebaseAnalytics();
    }

    /**
     * Initialize Firebase Analytics
     */
    private void initFirebaseAnalytics() {
        try {
            firebaseAnalytics = FirebaseAnalytics.getInstance(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
