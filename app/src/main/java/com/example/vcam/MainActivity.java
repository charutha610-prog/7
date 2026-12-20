package com.example.vcam;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
 private static final int PICK=1001;
 private ImageView image;
 private VideoView video;
 private TextView status;
 private String requestAction;
 private Uri outputUri;
 private boolean externalRequest=false;

 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  Intent incoming=getIntent();
  requestAction=incoming.getAction();
  externalRequest="android.media.action.IMAGE_CAPTURE".equals(requestAction)||"android.media.action.VIDEO_CAPTURE".equals(requestAction);
  outputUri=incoming.getParcelableExtra(MediaStoreCompat.EXTRA_OUTPUT);
  buildUi();
  if(externalRequest) status.setText("Choose media to return to the requesting app");
 }
 private void buildUi(){
  LinearLayout page=new LinearLayout(this); page.setOrientation(1); page.setPadding(24,28,24,24); page.setBackgroundColor(Color.rgb(15,18,28));
  TextView title=new TextView(this); title.setText("VCam"); title.setTextSize(30); title.setTextColor(-1); title.setGravity(Gravity.CENTER); page.addView(title,lp());
  status=new TextView(this); status.setText("Select a photo or video"); status.setTextColor(-1); status.setGravity(Gravity.CENTER); status.setPadding(8,14,8,14); page.addView(status,lp());
  LinearLayout frame=new LinearLayout(this); frame.setGravity(Gravity.CENTER); frame.setBackgroundColor(Color.BLACK);
  LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,0,1); fp.setMargins(0,10,0,16); page.addView(frame,fp);
  image=new ImageView(this); image.setVisibility(View.GONE); image.setScaleType(ImageView.ScaleType.FIT_CENTER); frame.addView(image,new LinearLayout.LayoutParams(-1,-1));
  video=new VideoView(this); video.setVisibility(View.GONE); frame.addView(video,new LinearLayout.LayoutParams(-1,-1));
  Button choose=button("Choose Photo / Video"); choose.setOnClickListener(v->openPicker()); page.addView(choose,lp());
  Button confirm=button("Use selected media"); confirm.setOnClickListener(v->finishWithSelection()); page.addView(confirm,lp());
  Button clear=button("Clear"); clear.setOnClickListener(v->clear()); page.addView(clear,lp());
  TextView note=new TextView(this); note.setText("Works with apps that request capture through Android's standard camera intents. Apps using their own embedded Camera2 preview may continue to use the physical camera."); note.setTextColor(Color.LTGRAY); note.setTextSize(12); note.setPadding(0,12,0,0); page.addView(note,lp());
  setContentView(page);
 }
 private LinearLayout.LayoutParams lp(){return new LinearLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT);}
 private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
 private void openPicker(){
  Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*");
  i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"});
  i.addCategory(Intent.CATEGORY_OPENABLE);
  startActivityForResult(i,PICK);
 }
 @Override protected void onActivityResult(int req,int res,Intent d){
  super.onActivityResult(req,res,d);
  if(req!=PICK||res!=RESULT_OK||d==null||d.getData()==null)return;
  Uri u=d.getData(); String t=getContentResolver().getType(u);
  getIntent().setData(u);
  if(t!=null&&t.startsWith("video/"))showVideo(u);
  else if(t!=null&&t.startsWith("image/"))showImage(u);
  else Toast.makeText(this,"Select an image or video",Toast.LENGTH_SHORT).show();
 }
 private void showImage(Uri u){video.stopPlayback();video.setVisibility(View.GONE);image.setImageURI(u);image.setVisibility(View.VISIBLE);status.setText("Photo selected");}
 private void showVideo(Uri u){image.setImageDrawable(null);image.setVisibility(View.GONE);video.setVisibility(View.VISIBLE);video.setVideoURI(u);video.setMediaController(new MediaController(this));video.setOnPreparedListener(p->{p.setLooping(true);video.start();status.setText("Video selected");});}
 private void finishWithSelection(){
  Uri selected=getIntent().getData();
  if(selected==null){Toast.makeText(this,"Choose a photo or video first",Toast.LENGTH_SHORT).show();return;}
  String mime=getContentResolver().getType(selected);
  if(externalRequest && requestAction.equals("android.media.action.IMAGE_CAPTURE") && (mime==null||!mime.startsWith("image/"))){Toast.makeText(this,"This app requested a photo",Toast.LENGTH_SHORT).show();return;}
  if(externalRequest && requestAction.equals("android.media.action.VIDEO_CAPTURE") && (mime==null||!mime.startsWith("video/"))){Toast.makeText(this,"This app requested a video",Toast.LENGTH_SHORT).show();return;}
  try {
   if(outputUri!=null){
    try(InputStream in=getContentResolver().openInputStream(selected); OutputStream out=getContentResolver().openOutputStream(outputUri)){
     if(in==null||out==null)throw new Exception("Unable to open media");
     byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0)out.write(buf,0,n);
    }
    Intent result=new Intent(); result.setData(outputUri); result.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); setResult(RESULT_OK,result);
   } else {
    Intent result=new Intent(); result.setData(selected); result.setClipData(android.content.ClipData.newUri(getContentResolver(),"VCam media",selected));
    result.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); setResult(RESULT_OK,result);
   }
   finish();
  } catch(Exception e){Toast.makeText(this,"Could not return selected media: "+e.getMessage(),Toast.LENGTH_LONG).show();}
 }
 private void clear(){video.stopPlayback();video.setVisibility(View.GONE);image.setImageDrawable(null);image.setVisibility(View.GONE);getIntent().setData(null);status.setText("Select a photo or video");}
 static class MediaStoreCompat { static final String EXTRA_OUTPUT="output"; }
}
