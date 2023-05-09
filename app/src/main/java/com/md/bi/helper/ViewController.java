package com.md.bi.helper;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import com.github.lassana.recorder.AudioRecorder;
import com.md.bi.R;
import com.md.bi.logger.AppLogger;


import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class ViewController {
    public static AudioRecorder mAudioRecorder;
    public static Uri saveCurrentRecordToMediaDB(final String fileName, Context context) {
        ///  if (mAudioRecordUri != null) return mAudioRecordUri;

            Uri mAudioRecordUri = null;
        try {
            final Resources res = context.getResources();
            final ContentValues cv = new ContentValues();
            final File file = new File(fileName);
            final long current = System.currentTimeMillis();
            final long modDate = file.lastModified();
            final Date date = new Date(current);
            final String dateTemplate = res.getString(R.string.audio_db_title_format);
            final SimpleDateFormat formatter = new SimpleDateFormat(dateTemplate, Locale.getDefault());
            final String title = formatter.format(date);
            final long sampleLengthMillis = 1;
            // Lets label the recorded audio file as NON-MUSIC so that the file
            // won't be displayed automatically, except for in the playlist.
            cv.put(MediaStore.Audio.Media.IS_MUSIC, "0");

            cv.put(MediaStore.Audio.Media.TITLE, title);
            cv.put(MediaStore.Audio.Media.DATA, file.getAbsolutePath());
            cv.put(MediaStore.Audio.Media.DATE_ADDED, (int) (current / 1000));
            cv.put(MediaStore.Audio.Media.DATE_MODIFIED, (int) (modDate / 1000));
            cv.put(MediaStore.Audio.Media.DURATION, sampleLengthMillis);
            cv.put(MediaStore.Audio.Media.MIME_TYPE, "audio/*");
            cv.put(MediaStore.Audio.Media.ARTIST, res.getString(R.string.audio_db_artist_name));
            cv.put(MediaStore.Audio.Media.ALBUM, res.getString(R.string.audio_db_album_name));

            Log.d("YAG", "Inserting audio record: " + cv.toString());

            final ContentResolver resolver = context.getContentResolver();
            final Uri base = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            Log.d("YAG", "ContentURI: " + base);

            mAudioRecordUri = resolver.insert(base, cv);
            if (mAudioRecordUri == null) {
                return null;
            }
        }
        catch (Exception ex)
        {
            AppLogger.i("Audio Execption",ex.getMessage());
        }

        return mAudioRecordUri;
    }
}
