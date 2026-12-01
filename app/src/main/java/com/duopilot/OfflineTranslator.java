package com.duopilot;
import android.content.Context;
import com.google.mlkit.nl.translate.*;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.android.gms.tasks.Tasks;
import java.util.concurrent.TimeUnit;
import java.util.Locale;
public final class OfflineTranslator {
 public static boolean isSpanish(String text) {
  String s=" "+java.text.Normalizer.normalize(text.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","")+" ";
  int es=0,fr=0;
  for(String w:new String[]{" ella "," el "," los "," las "," una "," todos "," aprendio "," dialogos "," tengo "," quiero "," esta "," estoy "," nosotros "," ustedes "," que "," para "," con "})if(s.contains(w))es++;
  for(String w:new String[]{" elle "," il "," ils "," elles "," les "," des "," une "," tous "," appris "," dialogues "," suis "," vous "," nous "," avec "," dans "," est "," sont "," ici "," ailleurs "," je "})if(s.contains(w))fr++;
  return es>fr;
 }
 public static String translate(Context context,String text) throws Exception {
  return translate(context,text,isSpanish(text));
 }
 public static String translate(Context context,String text,boolean spanishToFrench) throws Exception {
  TranslatorOptions options=new TranslatorOptions.Builder()
   .setSourceLanguage(spanishToFrench?TranslateLanguage.SPANISH:TranslateLanguage.FRENCH)
   .setTargetLanguage(spanishToFrench?TranslateLanguage.FRENCH:TranslateLanguage.SPANISH).build();
  Translator translator=Translation.getClient(options);
  try {
   Tasks.await(translator.downloadModelIfNeeded(new DownloadConditions.Builder().build()),120,TimeUnit.SECONDS);
   return Tasks.await(translator.translate(text),60,TimeUnit.SECONDS);
  } finally {translator.close();}
 }
 private OfflineTranslator(){}
}
