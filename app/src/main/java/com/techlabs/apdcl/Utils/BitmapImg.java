package com.techlabs.apdcl.Utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;

public class BitmapImg {
    public static Bitmap Battery() {
        String text = "BAT";
        int textSize = 38;
        int textColor = Color.BLACK;
        int backgroundColor = Color.TRANSPARENT;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.CENTER);
        Rect textBounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), textBounds);
        int width = textBounds.width() + 20;
        int height = textBounds.height() + 20;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(backgroundColor);
        canvas.drawText(text, width / 2f, height / 2f + textBounds.height() / 2f, paint);
        return bitmap;
    }

    public static Bitmap Wind() {
        String text = "WND";
        int textSize = 38;
        int textColor = Color.BLACK;
        int backgroundColor = Color.TRANSPARENT;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.CENTER);
        Rect textBounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), textBounds);
        int width = textBounds.width() + 20;
        int height = textBounds.height() + 20;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(backgroundColor);
        canvas.drawText(text, width / 2f, height / 2f + textBounds.height() / 2f, paint);
        return bitmap;
    }

    public static Bitmap PhotoVoltaic() {
        String text = "PV";
        int textSize = 38;
        int textColor = Color.BLACK;
        int backgroundColor = Color.TRANSPARENT;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.CENTER);
        Rect textBounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), textBounds);
        int width = textBounds.width() + 20;
        int height = textBounds.height() + 20;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(backgroundColor);
        canvas.drawText(text, width / 2f, height / 2f + textBounds.height() / 2f, paint);
        return bitmap;
    }
    public static Bitmap Spotload(){
        String text = "\u3403";
        int textSize = 85;
        int textColor = Color.BLACK;
        int backgroundColor = Color.TRANSPARENT;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.CENTER);
        Rect textBounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), textBounds);
        int width = textBounds.width() + 16;
        int height = textBounds.height() + 16;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(backgroundColor);
        canvas.drawText(text, width / 2f, height / 2f + textBounds.height() / 2f, paint);
        return bitmap;
    }

    public static Bitmap Shuntcapacitor(){
        String text = "M";
        int textSize = 26;
        int circleSize = 48; // circle diameter including stroke
        int strokeWidth = 5;
        int stemLength = 14;
        int textColor = Color.BLACK;
        int backgroundColor = Color.TRANSPARENT;
        int width = circleSize + 4;
        int height = circleSize + stemLength + 2;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(backgroundColor);
        float centerX = width / 2f;
        float centerY = 2 + circleSize / 2f;

        Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(textColor);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(strokeWidth);
        canvas.drawCircle(centerX, centerY, (circleSize - strokeWidth) / 2f, linePaint);
        canvas.drawLine(centerX, centerY + circleSize / 2f - strokeWidth, centerX, height, linePaint);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        Rect textBounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), textBounds);
        canvas.drawText(text, centerX, centerY + textBounds.height() / 2f, paint);

        int paddingLeft = 0; // Left padding in pixels
        int paddingTop = 0; // Top padding in pixels
        int paddingRight = 0; // Right padding in pixels
        int paddingBottom = height; // Bottom padding in pixels, keeps the stem end at the bitmap center
        int newWidth = bitmap.getWidth() + paddingLeft + paddingRight;
        int newHeight = bitmap.getHeight() + paddingTop + paddingBottom;
        Bitmap paddedBitmap = Bitmap.createBitmap(newWidth, newHeight, bitmap.getConfig());
        Canvas canva = new Canvas(paddedBitmap);
        canva.drawBitmap(bitmap, paddingLeft, paddingTop, null);
        return paddedBitmap;
    }
}
