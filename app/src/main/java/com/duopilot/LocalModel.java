package com.duopilot;
import android.content.Context;
import android.net.Uri;
import java.io.*;
public final class LocalModel {
 public static File file(Context context){return new File(context.getFilesDir(),"model.gguf");}
 public static boolean available(Context context){return file(context).isFile();}
 public static void importModel(Context context,Uri uri) throws IOException {
 File target=file(context), temp=new File(context.getFilesDir(),"model.partial");
 try(InputStream raw=context.getContentResolver().openInputStream(uri)){
 if(raw==null)throw new IOException("Cannot open model");
 try(DataInputStream in=new DataInputStream(new BufferedInputStream(raw));OutputStream out=new BufferedOutputStream(new FileOutputStream(temp))){
 byte[] magic=new byte[4];in.readFully(magic);
 if(magic[0]!=71||magic[1]!=71||magic[2]!=85||magic[3]!=70)throw new IOException("Invalid GGUF");
 out.write(magic);byte[] buffer=new byte[65536];int n;long size=4;
 while((n=in.read(buffer))!=-1){size+=n;if(size>3000000000L)throw new IOException("Model too large");out.write(buffer,0,n);}
 }
 if(!temp.renameTo(target))throw new IOException("Cannot install model");
 }finally{if(temp.exists())temp.delete();}
 }
}
