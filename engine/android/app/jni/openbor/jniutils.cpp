#include "jniutils.h"
#include <jni.h>
#include <string.h>
#include "SDL.h"

#define ACTIVITY_CLS_NAME "GameActivity"

void jniutils_get_incoming_pak_path(char* buffer)
{
  buffer[0] = '\0';

  JNIEnv *env = (JNIEnv*)SDL_AndroidGetJNIEnv();
  jobject activity = (jobject)SDL_AndroidGetActivity();
  jclass cls = env->GetObjectClass(activity);
  jmethodID methodId = env->GetStaticMethodID(
      cls, "jni_get_incoming_pak_path", "()Ljava/lang/String;");

  if (methodId != NULL)
  {
    jstring path = static_cast<jstring>(env->CallStaticObjectMethod(cls, methodId));
    if (path != NULL)
    {
      const char *value = env->GetStringUTFChars(path, NULL);
      if (value != NULL)
      {
        strncpy(buffer, value, 4095);
        buffer[4095] = '\0';
        env->ReleaseStringUTFChars(path, value);
      }
      env->DeleteLocalRef(path);
    }
  }

  env->DeleteLocalRef(cls);
  env->DeleteLocalRef(activity);
}

void jniutils_vibrate_device()
{
  // retrieve the JNI environment
  JNIEnv  *env = (JNIEnv*)SDL_AndroidGetJNIEnv();

  // retrieve the Java instance of the GameActivity
  jobject activity = (jobject)SDL_AndroidGetActivity();

  // find the Java class of the activity. It should be GameActivity.
  jclass cls = env->GetObjectClass(activity);

  // find the identifier of the method to call
  jmethodID method_id = env->GetStaticMethodID(cls, "jni_vibrate", "()V");

  // effectively call the Java method
  env->CallStaticVoidMethod(cls, method_id);

  // clean up the local references
  env->DeleteLocalRef(cls);
  env->DeleteLocalRef(activity);
}
