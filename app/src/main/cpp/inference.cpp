#include <jni.h>
#include <llama.h>
#include <string>
#include <vector>
#include <algorithm>
#include <chrono>
#include <android/log.h>
static bool expired(void* p){return std::chrono::steady_clock::now() > *static_cast<std::chrono::steady_clock::time_point*>(p);}
#define LOG(s) __android_log_print(ANDROID_LOG_INFO,"DuoPilot", "%s",s)
struct Engine { llama_model *model; };
extern "C" JNIEXPORT jlong JNICALL Java_com_duopilot_LocalInference_nativeOpen(JNIEnv* env,jclass,jstring path){
 const char* p=env->GetStringUTFChars(path,nullptr);
 if(!p)return 0;
 llama_backend_init();
 auto params=llama_model_default_params();params.n_gpu_layers=0;
 auto* model=llama_model_load_from_file(p,params);
 env->ReleaseStringUTFChars(path,p);
 return model?reinterpret_cast<jlong>(new Engine{model}):0;
}
extern "C" JNIEXPORT void JNICALL Java_com_duopilot_LocalInference_nativeClose(JNIEnv*,jclass,jlong h){
 auto* e=reinterpret_cast<Engine*>(h);if(e){llama_model_free(e->model);delete e;}
}
extern "C" JNIEXPORT jstring JNICALL Java_com_duopilot_LocalInference_nativeGenerate(JNIEnv* env,jclass,jlong h,jstring input,jint maxTokens){
 auto* e=reinterpret_cast<Engine*>(h);if(!e)return nullptr;
 const char* s=env->GetStringUTFChars(input,nullptr);if(!s)return nullptr;
 std::string prompt="<|im_start|>system\nEres un tutor multilingue. Traduce la frase completa al idioma de las opciones disponibles, salvo que se indique expresamente otro idioma. Si las opciones son espanolas, responde en espanol, nunca en ingles. Usa solo palabras del banco, respetando sus repeticiones. Ejemplo: Bonjour. Opciones: Hola, coche. Respuesta: Hola. Devuelve exclusivamente la traduccion completa, sin explicaciones, o INSUFFICIENT si faltan palabras.<|im_end|>\n<|im_start|>user\n"+std::string(s)+"<|im_end|>\n<|im_start|>assistant\n";
 env->ReleaseStringUTFChars(input,s);
 auto* vocab=llama_model_get_vocab(e->model);
 std::vector<llama_token> tokens(2048);
 int n=llama_tokenize(vocab,prompt.data(),prompt.size(),tokens.data(),tokens.size(),false,true);
 if(n<=0||n>450)return env->NewStringUTF("INSUFFICIENT");
 auto deadline=std::chrono::steady_clock::now()+std::chrono::seconds(45);
 LOG("Creating context");
 auto cp=llama_context_default_params();cp.abort_callback=expired;cp.abort_callback_data=&deadline;cp.n_ctx=512;cp.n_batch=512;cp.n_ubatch=32;cp.n_threads=4;cp.n_threads_batch=4;
 auto* ctx=llama_init_from_model(e->model,cp);if(!ctx)return nullptr;
 auto* sampler=llama_sampler_init_greedy();
 auto batch=llama_batch_get_one(tokens.data(),n);
 std::string result;
 LOG("Starting decode");
 for(int i=0;i<std::min(64,(int)maxTokens);i++){
 if(std::chrono::steady_clock::now()>deadline){result="Tiempo de procesamiento excedido";break;}
 if(llama_decode(ctx,batch)!=0){result=expired(&deadline)?"Tiempo de procesamiento excedido":"Error de inferencia";break;}
 auto token=llama_sampler_sample(sampler,ctx,-1);
 if(llama_vocab_is_eog(vocab,token))break;
 char buf[512];int len=llama_token_to_piece(vocab,token,buf,sizeof(buf),0,true);
 if(len>0)result.append(buf,len);
 tokens[0]=token;batch=llama_batch_get_one(tokens.data(),1);
 }
 llama_sampler_free(sampler);llama_free(ctx);
 // Decode UTF-8 using Java rather than JNI modified UTF-8.
 jbyteArray bytes=env->NewByteArray(result.size());env->SetByteArrayRegion(bytes,0,result.size(),reinterpret_cast<const jbyte*>(result.data()));
 jclass cls=env->FindClass("java/lang/String");jmethodID ctor=env->GetMethodID(cls,"<init>","([BLjava/lang/String;)V");
 return (jstring)env->NewObject(cls,ctor,bytes,env->NewStringUTF("UTF-8"));
}
