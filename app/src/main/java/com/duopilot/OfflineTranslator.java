package com.duopilot;
import android.content.Context;
import com.google.mlkit.nl.translate.*;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.android.gms.tasks.Tasks;
import java.util.concurrent.TimeUnit;
public final class OfflineTranslator {
 public static String translate(Context context, String text) throws Exception {
  TranslatorOptions options=new TranslatorOptions.Builder()
   .setSourceLanguage(TranslateLanguage.FRENCH)
   .setTargetLanguage(TranslateLanguage.SPANISH).build();
  Translator translator=Translation.getClient(options);
  try {
   Tasks.await(translator.downloadModelIfNeeded(new DownloadConditions.Builder().build()),120,TimeUnit.SECONDS);
   return Tasks.await(translator.translate(text),60,TimeUnit.SECONDS);
  } finally {translator.close();}
 }
 private OfflineTranslator(){}
}
