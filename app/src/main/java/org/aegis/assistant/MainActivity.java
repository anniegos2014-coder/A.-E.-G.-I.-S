package org.aegis.assistant;
import android.app.Activity;import android.os.Bundle;import android.webkit.*;import android.content.pm.PackageManager;import android.Manifest;import androidx.webkit.WebViewAssetLoader;import java.util.ArrayList;
public class MainActivity extends Activity {
 WebView web; PermissionRequest pending;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);
 WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
 web.setWebViewClient(new WebViewClient(){public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !"appassets.androidplatform.net".equals(r.getUrl().getHost());}});
 web.setWebChromeClient(new WebChromeClient(){public void onPermissionRequest(PermissionRequest r){runOnUiThread(()->{if(!"https://appassets.androidplatform.net/".equals(r.getOrigin().toString())&&!"https://appassets.androidplatform.net".equals(r.getOrigin().toString())){r.deny();return;}if(pending!=null){r.deny();return;}pending=r;ArrayList<String> p=new ArrayList<>();for(String s:r.getResources()){String a=permission(s);if(a!=null&&checkSelfPermission(a)!=PackageManager.PERMISSION_GRANTED&&!p.contains(a))p.add(a);}if(p.isEmpty())finishPermission();else requestPermissions(p.toArray(new String[0]),10);});}public void onPermissionRequestCanceled(PermissionRequest r){if(pending==r)pending=null;}});
 web.loadUrl("https://appassets.androidplatform.net/assets/index.html");}
 String permission(String s){if(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(s))return Manifest.permission.CAMERA;if(PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(s))return Manifest.permission.RECORD_AUDIO;return null;}
 void finishPermission(){if(pending==null)return;ArrayList<String> ok=new ArrayList<>();for(String s:pending.getResources()){String a=permission(s);if(a!=null&&checkSelfPermission(a)==PackageManager.PERMISSION_GRANTED)ok.add(s);}if(ok.isEmpty())pending.deny();else pending.grant(ok.toArray(new String[0]));pending=null;}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==10)finishPermission();}
 @Override protected void onPause(){web.evaluateJavascript("if(typeof stopAll==='function')stopAll()",null);super.onPause();}
 @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}
