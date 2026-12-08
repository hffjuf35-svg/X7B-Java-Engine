package net.kdt.pojavlaunch.fragments;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import net.kdt.pojavlaunch.BuildConfig;
import net.kdt.pojavlaunch.authenticator.microsoft.MicrosoftBackgroundLogin;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;

public class MicrosoftLoginFragment extends Fragment {
    public static final String TAG = "MICROSOFT_LOGIN_FRAGMENT";
    private WebView mWebview;
    private String oauthState;
    private String verifier;
    // Technically the client is blank (or there is none) when the fragment is initialized
    private boolean mBlankClient = true;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        mWebview = (WebView) inflater.inflate(R.layout.fragment_microsoft_login, container, false);
        setWebViewSettings();
        if (savedInstanceState != null) {
            oauthState = savedInstanceState.getString("x7b_oauth_state");
            verifier = savedInstanceState.getString("x7b_pkce");
        }
        if (oauthState == null || verifier == null) startNewSession();
        else restoreWebViewState(savedInstanceState);
        return mWebview;
    }

    // WebView.restoreState() does not restore the WebSettings or the client, so set them there
    // separately. Note that general state should not be altered here (aka no loading pages, no manipulating back/front lists),
    // to avoid "undesirable side-effects"
    @SuppressLint("SetJavaScriptEnabled")
    private void setWebViewSettings() {
        WebSettings settings = mWebview.getSettings();
        settings.setJavaScriptEnabled(true);
        mWebview.setWebViewClient(new WebViewTrackClient());
        mBlankClient = false;
    }

    private void startNewSession() {
        if (BuildConfig.X7B_MICROSOFT_CLIENT_ID.isEmpty()) {
            mWebview.post(() -> {
                if (!isAdded() || getView() == null) return;
                new AlertDialog.Builder(requireContext())
                        .setMessage(R.string.x7b_microsoft_unconfigured)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> Tools.backToMainMenu(requireActivity()))
                        .setOnCancelListener(dialog -> Tools.backToMainMenu(requireActivity()))
                        .show();
            });
            return;
        }
        oauthState = randomUrlSafe();
        verifier = randomUrlSafe();
        String challenge;
        try {
            challenge = urlSafe(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        Uri login = Uri.parse("https://login.microsoftonline.com/consumers/oauth2/v2.0/authorize")
                .buildUpon()
                .appendQueryParameter("client_id", BuildConfig.X7B_MICROSOFT_CLIENT_ID)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("scope", MicrosoftBackgroundLogin.OAUTH_SCOPE)
                .appendQueryParameter("redirect_uri", MicrosoftBackgroundLogin.OAUTH_REDIRECT)
                .appendQueryParameter("state", oauthState)
                .appendQueryParameter("code_challenge", challenge)
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("prompt", "select_account")
                .build();
        mWebview.loadUrl(login.toString());
    }

    private static String randomUrlSafe() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return urlSafe(bytes);
    }

    private static String urlSafe(byte[] bytes) {
        return Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    private void restoreWebViewState(Bundle savedInstanceState) {
        Log.i("MSAuthFragment","Restoring state...");
        if(mWebview.restoreState(savedInstanceState) == null) {
            Log.w("MSAuthFragment", "Failed to restore state, starting afresh");
            // if, for some reason, we failed to restore our session,
            // just start afresh
            startNewSession();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        // If we have switched to a blank client and haven't fully gone though the lifecycle callbacks to restore it,
        // restore it here.
        if(mBlankClient) mWebview.setWebViewClient(new WebViewTrackClient());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        // Since the value cannot be null, just create a "blank" client. This is done to not let Android
        // kill us if something happens after the state gets saved, when we can't do fragment transitions
        mWebview.setWebViewClient(new WebViewClient());
        // For some dumb reason state is saved even when Android won't actually destroy the activity.
        // Let the fragment know that the client is blank so that we can restore it in onStart()
        // (it was the earliest lifecycle call actually invoked in this case)
        mBlankClient = true;
        super.onSaveInstanceState(outState);
        outState.putString("x7b_oauth_state", oauthState);
        outState.putString("x7b_pkce", verifier);
        mWebview.saveState(outState);
    }

    /* Expose webview actions to others */
    public boolean canGoBack(){ return mWebview.canGoBack();}
    public void goBack(){ mWebview.goBack();}

    /** Client to track when to sent the data to the launcher */
    class WebViewTrackClient extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return request.isForMainFrame() && handleRedirect(request.getUrl());
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return handleRedirect(Uri.parse(url));
        }

        private boolean handleRedirect(Uri callback) {
            if (!isAdded()) return false;
            Uri redirect = Uri.parse(MicrosoftBackgroundLogin.OAUTH_REDIRECT);
            if ("https".equals(callback.getScheme()) && redirect.getAuthority().equals(callback.getAuthority())
                    && redirect.getPath().equals(callback.getPath())) {
                String code = callback.getQueryParameter("code");
                if (oauthState != null && oauthState.equals(callback.getQueryParameter("state"))
                        && verifier != null && code != null && !code.isEmpty()) {
                    String oneUseVerifier = verifier;
                    oauthState = null;
                    verifier = null;
                    ExtraCore.setValue(ExtraConstants.MICROSOFT_LOGIN_TODO, new Uri.Builder()
                            .scheme("x7b").authority("oauth")
                            .appendQueryParameter("code", code)
                            .appendQueryParameter("verifier", oneUseVerifier).build());
                    Tools.backToMainMenu(requireActivity());
                } else if (oauthState != null && oauthState.equals(callback.getQueryParameter("state"))
                        && "access_denied".equals(callback.getQueryParameter("error"))) {
                    oauthState = null;
                    verifier = null;
                    Tools.backToMainMenu(requireActivity());
                } else {
                    Toast.makeText(requireContext(), R.string.x7b_login_invalid_response, Toast.LENGTH_LONG).show();
                }
                return true;
            }
            return false;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (!request.isForMainFrame() || !isAdded()) return;
            new AlertDialog.Builder(requireContext())
                    .setMessage(R.string.x7b_login_network_error)
                    .setPositiveButton(R.string.x7b_login_retry, (dialog, which) -> startNewSession())
                    .setNegativeButton(android.R.string.cancel, (dialog, which) -> Tools.backToMainMenu(requireActivity()))
                    .show();
        }
    }


}
