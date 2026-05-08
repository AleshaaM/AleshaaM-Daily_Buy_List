package com.example.dailybuylist1;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;

/*
  أدوات إدارة الصوت (MediaPlayer) – نمط Singleton عملي.
  يقوم بتحميل الملف مرة واحدة وتشغيله عند الطلب مع إعادة التشغيل من البداية.
 */
public class SoundUtils {
    private static MediaPlayer mediaPlayer;

    /*
      تهيئة MediaPlayer. ل استدعاؤها من MainActivity.onCreate().
     * @param context سياق التطبيق (يفضل ApplicationContext)
     */
    public static void init(Context context) {
        if (mediaPlayer == null) {

            Context appContext = context.getApplicationContext();
            mediaPlayer = MediaPlayer.create(appContext, R.raw.audio);
            if (mediaPlayer != null) {
                mediaPlayer.setAudioAttributes(
                        new AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .build()
                );
                mediaPlayer.setVolume(0.8f, 0.8f);
                mediaPlayer.setOnCompletionListener(mp -> {

                });
            }
        }
    }

    /*
     * يُشغّل الصوت مرة واحدة. إذا كان الصوت قيد التشغيل، يتوقف ويعاد تشغيله من البداية.
     */
    public static void playClickSound() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.seekTo(0); // العودة للبداية

                } else {
                    mediaPlayer.seekTo(0);
                }
                mediaPlayer.start();
            } catch (IllegalStateException e) {
                // في حالات نادرة، تجاهل
            }
        }
    }
}