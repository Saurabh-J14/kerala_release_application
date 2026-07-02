package com.techlabs.apdcl.Utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class FileUtil {

    public static File getFile(Context context, Uri uri) throws IOException {

        String fileName = getFileName(context, uri);

        File file = new File(context.getCacheDir(), fileName);

        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        FileOutputStream outputStream = new FileOutputStream(file);

        byte[] buffer = new byte[4096];
        int read;

        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }

        outputStream.flush();
        outputStream.close();
        inputStream.close();

        return file;
    }

    private static String getFileName(Context context, Uri uri) {

        String result = "upload_file";

        Cursor cursor = context.getContentResolver().query(uri, null, null, null, null);

        if (cursor != null) {

            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);

            if (cursor.moveToFirst() && nameIndex != -1) {
                result = cursor.getString(nameIndex);
            }

            cursor.close();
        }

        return result;
    }

}
