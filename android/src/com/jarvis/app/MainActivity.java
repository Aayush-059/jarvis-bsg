package com.jarvis.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;

// JARVIS for Android: opens the published JARVIS app in a full-screen window.
public class MainActivity extends Activity {
  static final String APP_URL = "https://jarvis-bsg.lovable.app";
  static final String HOST = Uri.parse(APP_URL).getHost();
  WebView web;
  WebMessagePort nativePort;
  final BridgeState bridgeState = new BridgeState();
  final Runnable bridgeRetry = new Runnable() {
    @Override public void run() {
      if (bridgeState.shouldOffer(ownPage())) bridge();
      handler.postDelayed(this, 2000);
    }
  };
  int commandGeneration;
  java.util.Set<String> approved = new java.util.HashSet<String>();
  android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());

  void closeBridge() { commandGeneration++; bridgeState.reset(); approved.clear(); if (nativePort != null) { nativePort.close(); nativePort = null; } if (PhoneService.instance != null) PhoneService.instance.halt(); }
  boolean ownPage() { return APP_URL.equals(web.getUrl()) || (APP_URL + "/").equals(web.getUrl()); }
  void bridge() {
    if (!bridgeState.shouldOffer(ownPage())) return;
    if (nativePort != null) nativePort.close();
    WebMessagePort[] ports = web.createWebMessageChannel();
    nativePort = ports[0];
    final WebMessagePort source = nativePort;
    source.setWebMessageCallback(new WebMessagePort.WebMessageCallback() {
      @Override public void onMessage(WebMessagePort p, WebMessage m) {
        if (!ownPage() || source != nativePort) return;
        try {
          if (m.getData() == null || m.getData().length() > 8000) return;
          org.json.JSONObject r = new org.json.JSONObject(m.getData());
          String id = r.getString("id"), action = r.getString("action");
          org.json.JSONObject in = r.getJSONObject("input");
          if (id.length() > 80) return;
          bridgeState.received();
          PhoneService.Reply reply = result -> {
            if (source != nativePort || !ownPage()) return;
            try { org.json.JSONObject out = new org.json.JSONObject(); out.put("id",id); out.put("result",result); source.postMessage(new WebMessage(out.toString())); } catch (Exception e) {}
          };
          if (action.equals("stop")) { commandGeneration++; if (PhoneService.instance != null) PhoneService.instance.halt(); reply.done(PhoneService.result(true,null)); bridgeState.reset(); }
          else if (action.equals("apps")) pickApps(reply);
          else if (action.equals("accessibility")) {
            new android.app.AlertDialog.Builder(MainActivity.this).setTitle("Optional YouTube screen access")
              .setMessage("Enable JARVIS only if you consent to sharing approved YouTube screen text with your AI. Every action asks again. Other apps, passwords and payment actions are blocked.")
              .setPositiveButton("Open Android settings", (d,w) -> { startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)); reply.done(PhoneService.result(false,"Enable JARVIS, return, then approve a YouTube launch.")); })
              .setNegativeButton("Cancel", (d,w) -> reply.done(PhoneService.result(false,"Declined."))).show();
          }
          else if (action.equals("android_open_app")) {
            if (!in.optString("target").isEmpty()) openByName(in.optString("target"), reply);
            else launch(in.optString("package_name"),reply);
          }
          else if (action.equals("android_read_screen") || action.equals("android_click") || action.equals("android_type")) {
            if (PhoneService.instance == null) reply.done(PhoneService.result(false,"Optional accessibility service is off."));
            else PhoneService.instance.request(action,in,reply);
          } else reply.done(PhoneService.result(false,"Unknown Android action."));
        } catch (Exception e) {}
      }
    }, handler);
    web.postWebMessage(new WebMessage("jarvis-native-v1", new WebMessagePort[]{ports[1]}), Uri.parse(APP_URL));
  }
  void pickApps(PhoneService.Reply reply) {
    java.util.List<android.content.pm.ResolveInfo> apps = getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
    java.util.ArrayList<android.content.pm.ResolveInfo> filtered = new java.util.ArrayList<>();
    for (android.content.pm.ResolveInfo a : apps) if (!a.activityInfo.packageName.equals(getPackageName()) && !a.activityInfo.packageName.equals("com.android.settings")) filtered.add(a);
    String[] labels = new String[filtered.size()]; boolean[] checked = new boolean[labels.length];
    for (int i=0;i<labels.length;i++) { labels[i]=filtered.get(i).loadLabel(getPackageManager()).toString(); checked[i]=approved.contains(filtered.get(i).activityInfo.packageName); }
    new android.app.AlertDialog.Builder(this).setTitle("Allow JARVIS to open apps")
      .setMultiChoiceItems(labels, checked, (d,i,c)->checked[i]=c)
      .setPositiveButton("Save", (d,w)-> {
        approved.clear(); org.json.JSONArray a = new org.json.JSONArray();
        try { for(int i=0;i<labels.length;i++) if(checked[i]) { String pkg=filtered.get(i).activityInfo.packageName; approved.add(pkg); org.json.JSONObject o = new org.json.JSONObject(); o.put("label",labels[i]); o.put("package_name",pkg); a.put(o); } org.json.JSONObject r=PhoneService.result(true,null); r.put("apps",a); reply.done(r); } catch(Exception e) { reply.done(PhoneService.result(false,"Picker failed.")); }
      }).setNegativeButton("Cancel",(d,w)->reply.done(PhoneService.result(false,"Declined."))).show();
  }
  void launch(String pkg, PhoneService.Reply reply) {
    final int stamp = commandGeneration;
    Intent launch = approved.contains(pkg) ? getPackageManager().getLaunchIntentForPackage(pkg) : null;
    if(launch == null) { reply.done(PhoneService.result(false,"Choose this installed app in the phone app picker first.")); return; }
    new android.app.AlertDialog.Builder(this).setTitle("Open approved app?").setMessage(pkg + "\nYouTube screen actions are optional and require approval each time.")
      .setPositiveButton("Open", (d,w)-> {
        if (stamp != commandGeneration || !ownPage()) { reply.done(PhoneService.result(false,"Launch cancelled by stop or navigation.")); return; }
        try { if(PhoneService.instance != null && PhonePolicy.screenAllowed(pkg)) PhoneService.instance.begin(); startActivity(launch); reply.done(PhoneService.result(false,"App launch requested; foreground state is not yet verified.")); }
        catch(Exception e) { reply.done(PhoneService.result(false,"App could not be opened.")); }
      }).setNegativeButton("Cancel",(d,w)->reply.done(PhoneService.result(false,"Declined."))).show();
  }

  void openByName(String name, PhoneService.Reply reply) {
    if (name.length() > 200 || AppOpeningPolicy.normalize(name).isEmpty()) { reply.done(PhoneService.result(false,"Invalid app name.")); return; }
    org.json.JSONObject destination = null;
    try (java.io.InputStream stream = getAssets().open("app-destinations.json")) {
      java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
      byte[] buffer = new byte[4096]; int count;
      while ((count = stream.read(buffer)) != -1) bytes.write(buffer,0,count);
      org.json.JSONArray catalog = new org.json.JSONArray(bytes.toString("UTF-8"));
      for (int i=0; i<catalog.length(); i++) {
        org.json.JSONObject item = catalog.getJSONObject(i);
        boolean match = AppOpeningPolicy.matches(name,item.getString("id")) || AppOpeningPolicy.matches(name,item.getString("label"));
        org.json.JSONArray aliases = item.getJSONArray("aliases");
        for (int j=0; j<aliases.length(); j++) match |= AppOpeningPolicy.matches(name,aliases.getString(j));
        if (match) { destination = item; break; }
      }
    } catch(Exception e) { reply.done(PhoneService.result(false,"Official app catalog unavailable. Nothing opened.")); return; }
    java.util.Set<String> packages = new java.util.HashSet<>();
    try { if (destination != null) { org.json.JSONArray list = destination.getJSONArray("packages"); for(int i=0;i<list.length();i++) packages.add(list.getString(i)); } } catch(Exception e) { return; }
    java.util.ArrayList<android.content.pm.ResolveInfo> matches = new java.util.ArrayList<>();
    java.util.Set<String> seen = new java.util.HashSet<>();
    for (android.content.pm.ResolveInfo app : getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)) {
      String pkg = app.activityInfo.packageName;
      if (pkg.equals(getPackageName()) || pkg.equals("com.android.settings")) continue;
      if ((packages.contains(pkg) || AppOpeningPolicy.matches(name,app.loadLabel(getPackageManager()).toString())) && seen.add(pkg)) matches.add(app);
    }
    if (matches.size() == 1) { confirmNamedLaunch(matches.get(0),reply); return; }
    if (matches.size() > 1) {
      final int stamp = commandGeneration;
      String[] labels = new String[matches.size()];
      for(int i=0;i<labels.length;i++) labels[i]=matches.get(i).loadLabel(getPackageManager()) + " (" + matches.get(i).activityInfo.packageName + ")";
      new android.app.AlertDialog.Builder(this).setTitle("Which installed app?").setItems(labels,(d,i)-> {
        if(stamp != commandGeneration || !ownPage()) { reply.done(PhoneService.result(false,"Request stopped.")); return; }
        confirmNamedLaunch(matches.get(i),reply);
      }).setNegativeButton("Cancel",(d,w)->reply.done(PhoneService.result(false,"Declined."))).setOnCancelListener(d->reply.done(PhoneService.result(false,"Declined."))).show();
      return;
    }
    if (destination == null) { reply.done(PhoneService.result(false,"No matching installed app or known official website. Check the app name; no website was guessed.")); return; }
    final String url = destination.optString("url"), label = destination.optString("label");
    final int stamp = commandGeneration;
    new android.app.AlertDialog.Builder(this).setTitle("App not installed — open website?").setMessage(label + "\n" + url + "\nOpens in your browser. This does not connect an account or run mobile gameplay.")
      .setPositiveButton("Open website",(d,w)-> {
        if(stamp != commandGeneration || !ownPage()) { reply.done(PhoneService.result(false,"Request stopped.")); return; }
        try {
          // Choose a real browser explicitly so Android cannot redirect into an app link.
          Intent browser = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER);
          android.content.pm.ResolveInfo resolved = getPackageManager().resolveActivity(browser,PackageManager.MATCH_DEFAULT_ONLY);
          if(resolved == null || resolved.activityInfo == null || resolved.activityInfo.packageName.equals("android")) { reply.done(PhoneService.result(false,"Set a default browser on your phone, then try again.")); return; }
          Intent view = new Intent(Intent.ACTION_VIEW,Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE).setPackage(resolved.activityInfo.packageName);
          startActivity(view);
          org.json.JSONObject result = PhoneService.result(false,"Official website launch requested; browser page is not verified."); result.put("requested",true); result.put("opened",url); result.put("mode","website"); reply.done(result);
        } catch(Exception e) { reply.done(PhoneService.result(false,"Browser could not be opened. Nothing verified.")); }
      }).setNegativeButton("Cancel",(d,w)->reply.done(PhoneService.result(false,"Declined."))).setOnCancelListener(d->reply.done(PhoneService.result(false,"Declined."))).show();
  }
  void confirmNamedLaunch(android.content.pm.ResolveInfo app, PhoneService.Reply reply) {
    final String pkg = app.activityInfo.packageName;
    final int stamp = commandGeneration;
    new android.app.AlertDialog.Builder(this).setTitle("Open installed app?").setMessage(app.loadLabel(getPackageManager()) + "\n" + pkg)
      .setPositiveButton("Open",(d,w)-> {
        if(stamp != commandGeneration || !ownPage()) { reply.done(PhoneService.result(false,"Request stopped.")); return; }
        try {
          // Use the exact launcher selected from the installed-app query, not a second
          // package-level resolution that can select a different activity or fail.
          android.content.ComponentName component = new android.content.ComponentName(pkg, app.activityInfo.name);
          android.content.pm.ActivityInfo current = getPackageManager().getActivityInfo(component, 0);
          if(!current.enabled || !current.applicationInfo.enabled || !current.exported) { reply.done(PhoneService.result(false,"This installed app is disabled or unavailable to JARVIS in this phone profile.")); return; }
          Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
          if(PhoneService.instance != null && PhonePolicy.screenAllowed(pkg)) PhoneService.instance.begin();
          startActivity(intent);
          org.json.JSONObject result = PhoneService.result(false,"Installed app launch requested; foreground state is not verified."); result.put("requested",true); result.put("mode","app"); result.put("package_name",pkg); reply.done(result);
        } catch(Exception e) { reply.done(PhoneService.result(false,"App could not be opened.")); }
      }).setNegativeButton("Cancel",(d,w)->reply.done(PhoneService.result(false,"Declined."))).setOnCancelListener(d->reply.done(PhoneService.result(false,"Declined."))).show();
  }

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    web.setBackgroundColor(Color.rgb(11, 18, 32));
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setAllowFileAccess(false);
    web.setWebViewClient(new WebViewClient() {
      @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap icon) { closeBridge(); }
      @Override public void onPageFinished(WebView v, String url) { handler.postDelayed(() -> bridge(), 2000); }
      // Other sites open in the phone's browser, never inside JARVIS.
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if (HOST.equals(u.getHost())) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) {}
        return true;
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame()) v.loadData("<body style='background:#0b1220;color:#cfe;font-family:sans-serif;padding:32px'><h2>JARVIS is offline</h2><p>Check your internet connection and reopen the app.</p></body>", "text/html", "utf-8");
      }
    });
    // Microphone only, only for the JARVIS site.
    web.setWebChromeClient(new WebChromeClient() {
      @Override public void onPermissionRequest(final PermissionRequest req) {
        runOnUiThread(new Runnable() { public void run() {
          if (!HOST.equals(req.getOrigin().getHost())) { req.deny(); return; }
          for (String r : req.getResources()) if (!PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) { req.deny(); return; }
          if (checkSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1);
            req.deny(); // user taps the mic again after allowing
          } else req.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
        }});
      }
    });
    setContentView(web);
    handler.post(bridgeRetry);
    if (b != null) web.restoreState(b); else web.loadUrl(APP_URL);
  }
  @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }
  @Override protected void onDestroy() { closeBridge(); handler.removeCallbacksAndMessages(null); web.destroy(); super.onDestroy(); }
  @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
