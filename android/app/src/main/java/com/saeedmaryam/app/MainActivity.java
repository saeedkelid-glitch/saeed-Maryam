package com.saeedmaryam.app;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Toast;
import java.io.OutputStream;
import android.webkit.*;
import androidx.webkit.WebViewAssetLoader;

public class MainActivity extends Activity {
  private WebView web;
  private int notificationId=100;
  private boolean active=true;
  private byte[] pendingPhoto;
  private static final String CHANNEL="sm_private_alerts";
  private ValueCallback<Uri[]> chooser;
  private PermissionRequest pending;
  private static final String ORIGIN="https://appassets.androidplatform.net";
  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    web=new WebView(this); setContentView(web);
    WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
    WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    web.setWebViewClient(new WebViewClient(){
      @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();return !("https".equals(u.getScheme())&&"appassets.androidplatform.net".equals(u.getHost())&&u.getPath()!=null&&u.getPath().startsWith("/assets/"));}
    });
    web.setWebChromeClient(new WebChromeClient(){
      @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
        if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;
        try{startActivityForResult(p.createIntent(),11);return true;}catch(Exception e){chooser.onReceiveValue(null);chooser=null;return false;}
      }
      @Override public void onPermissionRequest(PermissionRequest r){runOnUiThread(()->{
        if(!ORIGIN.equals(r.getOrigin().toString().replaceAll("/$",""))||!java.util.Arrays.asList(r.getResources()).contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)){r.deny();return;}
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});}
        else {if(pending!=null)pending.deny();pending=r;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},12);}
      });}
      @Override public void onPermissionRequestCanceled(PermissionRequest r){if(pending==r)pending=null;}
    });
    NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Messages and feelings",NotificationManager.IMPORTANCE_HIGH));
    web.addJavascriptInterface(new NativeBridge(),"SMNative");
    web.loadUrl(ORIGIN+"/assets/index.html");
  }
  private class NativeBridge {
    @JavascriptInterface public void enableNotifications(){runOnUiThread(()->{if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},13);else if(!getSystemService(NotificationManager.class).areNotificationsEnabled()){Intent i=new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);i.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName());startActivity(i);}});}
    @JavascriptInterface public void openWeb(){runOnUiThread(()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://saeedkelid-glitch.github.io/saeed-Maryam/"))));}
    @JavascriptInterface public void incoming(String body){runOnUiThread(()->{if(active||body==null||body.length()>120)return;NotificationManager nm=getSystemService(NotificationManager.class);if(!nm.areNotificationsEnabled())return;Intent i=new Intent(MainActivity.this,MainActivity.class);i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);PendingIntent pi=PendingIntent.getActivity(MainActivity.this,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification n=new Notification.Builder(MainActivity.this,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_email).setContentTitle("saeed Maryam").setContentText(body).setContentIntent(pi).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build();try{nm.notify(++notificationId,n);}catch(SecurityException ignored){}});}
    @JavascriptInterface public void savePhoto(String encoded,String name,String mime){if(encoded==null||encoded.length()>12000000||mime==null||!mime.matches("image/(jpeg|png|gif|webp|avif)"))return;new Thread(()->{try{byte[] bytes=Base64.decode(encoded,Base64.DEFAULT);if(bytes.length>8*1024*1024)throw new Exception();String safe=name==null?"photo.jpg":name.replaceAll("[^a-zA-Z0-9._ -]","_");if(safe.length()>100)safe=safe.substring(0,100);if(Build.VERSION.SDK_INT>=29){ContentValues v=new ContentValues();v.put(MediaStore.Images.Media.DISPLAY_NAME,safe);v.put(MediaStore.Images.Media.MIME_TYPE,mime);v.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/saeed Maryam");v.put(MediaStore.Images.Media.IS_PENDING,1);Uri uri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);if(uri==null)throw new Exception();try{try(OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null)throw new Exception();out.write(bytes);}v.clear();v.put(MediaStore.Images.Media.IS_PENDING,0);getContentResolver().update(uri,v,null,null);}catch(Exception e){getContentResolver().delete(uri,null,null);throw e;}runOnUiThread(()->Toast.makeText(MainActivity.this,"Photo saved to gallery",Toast.LENGTH_SHORT).show());}else{final String title=safe;runOnUiThread(()->{pendingPhoto=bytes;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType(mime);i.putExtra(Intent.EXTRA_TITLE,title);startActivityForResult(i,14);});}}catch(Exception e){runOnUiThread(()->Toast.makeText(MainActivity.this,"Could not save photo",Toast.LENGTH_SHORT).show());}}).start();}
  }
  @Override protected void onResume(){super.onResume();active=true;}
  @Override protected void onPause(){active=false;super.onPause();}
  @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==14){byte[] bytes=pendingPhoto;pendingPhoto=null;if(result==RESULT_OK&&data!=null&&bytes!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out!=null)out.write(bytes);Toast.makeText(this,"Photo saved",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Could not save photo",Toast.LENGTH_SHORT).show();}}}if(request==11&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));chooser=null;}}
  @Override public void onRequestPermissionsResult(int request,String[] p,int[] g){super.onRequestPermissionsResult(request,p,g);if(request==12&&pending!=null){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)pending.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else pending.deny();pending=null;}}
  @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
  @Override protected void onDestroy(){if(chooser!=null)chooser.onReceiveValue(null);if(pending!=null)pending.deny();web.destroy();super.onDestroy();}
}