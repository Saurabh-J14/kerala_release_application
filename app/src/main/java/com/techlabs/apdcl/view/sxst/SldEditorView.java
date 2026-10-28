package com.techlabs.apdcl.view.sxst;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Shows the SLD screenshot and lets the user crop it, draw on it, add arrows and write text.
 * Every edit is drawn straight into the bitmap, so getBitmap() is always the final image.
 */
public class SldEditorView extends View {

    public static final int TOOL_NONE = 0;
    public static final int TOOL_CROP = 1;
    public static final int TOOL_PEN = 2;
    public static final int TOOL_ARROW = 3;
    public static final int TOOL_TEXT = 4;

    public interface OnTextPointListener {
        // Tapped point in view coordinates, where the text box is placed
        void onTextPoint(float x, float y);
    }

    private Bitmap bitmap;
    private final Deque<Bitmap> history = new ArrayDeque<>();
    private int tool = TOOL_NONE;
    private OnTextPointListener textPointListener;

    private final Path penPath = new Path();
    private final Path arrowPath = new Path();
    private final RectF cropRect = new RectF();
    private float startX;
    private float startY;
    private float endX;
    private float endY;
    private float scale = 1f;
    private float offsetX;
    private float offsetY;
    private boolean filled;

    private final Paint penPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cropPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SldEditorView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        penPaint.setColor(Color.RED);
        penPaint.setStyle(Paint.Style.STROKE);
        penPaint.setStrokeCap(Paint.Cap.ROUND);
        penPaint.setStrokeJoin(Paint.Join.ROUND);
        textPaint.setColor(Color.RED);
        textPaint.setFakeBoldText(true);
        cropPaint.setColor(Color.parseColor("#183883"));
        cropPaint.setStyle(Paint.Style.STROKE);
        cropPaint.setStrokeWidth(3 * getResources().getDisplayMetrics().density);
    }

    public void setBitmap(Bitmap source) {
        bitmap = source.copy(Bitmap.Config.ARGB_8888, true);
        history.clear();
        filled = false;
        fillView();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        fillView();
    }

    // Cut the screenshot (from the centre) to the shape of this view once, so it fills the box from left to right
    private void fillView() {
        if (filled || bitmap == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        filled = true;
        float viewRatio = (float) getWidth() / getHeight();
        int w = Math.min(bitmap.getWidth(), Math.round(bitmap.getHeight() * viewRatio));
        int h = Math.min(bitmap.getHeight(), Math.round(bitmap.getWidth() / viewRatio));
        bitmap = Bitmap.createBitmap(bitmap, (bitmap.getWidth() - w) / 2, (bitmap.getHeight() - h) / 2, w, h)
                .copy(Bitmap.Config.ARGB_8888, true);
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    public void setTool(int tool) {
        this.tool = tool;
    }

    public int getTool() {
        return tool;
    }

    // Colour used by draw, arrow and text
    public void setColor(int color) {
        penPaint.setColor(color);
        textPaint.setColor(color);
    }

    public void setOnTextPointListener(OnTextPointListener listener) {
        textPointListener = listener;
    }

    // Text typed over the view is drawn into the bitmap at the same place and size
    public void addText(String text, float viewX, float viewY, float viewTextSize) {
        saveHistory();
        textPaint.setTextSize(viewTextSize / scale);
        new Canvas(bitmap).drawText(text, (viewX - offsetX) / scale, (viewY - offsetY) / scale, textPaint);
        invalidate();
    }

    public void undo() {
        if (!history.isEmpty()) {
            bitmap = history.pop();
            invalidate();
        }
    }

    private void saveHistory() {
        history.push(bitmap.copy(Bitmap.Config.ARGB_8888, true));
        if (history.size() > 5) {
            history.removeLast();
        }
    }

    private void drawArrow(Canvas canvas) {
        float head = penPaint.getStrokeWidth() * 5;
        double angle = Math.atan2(endY - startY, endX - startX);
        arrowPath.reset();
        arrowPath.moveTo(startX, startY);
        arrowPath.lineTo(endX, endY);
        arrowPath.moveTo((float) (endX - head * Math.cos(angle - Math.PI / 6)), (float) (endY - head * Math.sin(angle - Math.PI / 6)));
        arrowPath.lineTo(endX, endY);
        arrowPath.lineTo((float) (endX - head * Math.cos(angle + Math.PI / 6)), (float) (endY - head * Math.sin(angle + Math.PI / 6)));
        canvas.drawPath(arrowPath, penPaint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap == null) {
            return;
        }
        // Fit the bitmap in the view, touches are mapped back with the same scale and offset
        scale = Math.min((float) getWidth() / bitmap.getWidth(), (float) getHeight() / bitmap.getHeight());
        offsetX = (getWidth() - bitmap.getWidth() * scale) / 2f;
        offsetY = (getHeight() - bitmap.getHeight() * scale) / 2f;
        canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);
        canvas.drawBitmap(bitmap, 0, 0, null);
        if (tool == TOOL_PEN) {
            canvas.drawPath(penPath, penPaint);
        } else if (tool == TOOL_ARROW && (endX != startX || endY != startY)) {
            drawArrow(canvas);
        } else if (tool == TOOL_CROP && !cropRect.isEmpty()) {
            canvas.drawRect(cropRect, cropPaint);
        }
        canvas.restore();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (bitmap == null || tool == TOOL_NONE) {
            return false;
        }
        float x = Math.max(0, Math.min(bitmap.getWidth(), (event.getX() - offsetX) / scale));
        float y = Math.max(0, Math.min(bitmap.getHeight(), (event.getY() - offsetY) / scale));
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = x;
                startY = y;
                endX = x;
                endY = y;
                penPaint.setStrokeWidth(bitmap.getWidth() / 150f);
                if (tool == TOOL_PEN) {
                    penPath.reset();
                    penPath.moveTo(x, y);
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (tool == TOOL_PEN) {
                    penPath.lineTo(x, y);
                } else if (tool == TOOL_ARROW) {
                    endX = x;
                    endY = y;
                } else if (tool == TOOL_CROP) {
                    cropRect.set(Math.min(startX, x), Math.min(startY, y), Math.max(startX, x), Math.max(startY, y));
                }
                break;
            case MotionEvent.ACTION_UP:
                if (tool == TOOL_PEN) {
                    saveHistory();
                    new Canvas(bitmap).drawPath(penPath, penPaint);
                    penPath.reset();
                } else if (tool == TOOL_ARROW) {
                    if (Math.hypot(endX - startX, endY - startY) > 20) {
                        saveHistory();
                        drawArrow(new Canvas(bitmap));
                    }
                    endX = startX;
                    endY = startY;
                } else if (tool == TOOL_CROP) {
                    if (cropRect.width() > 20 && cropRect.height() > 20) {
                        saveHistory();
                        bitmap = Bitmap.createBitmap(bitmap, (int) cropRect.left, (int) cropRect.top, (int) cropRect.width(), (int) cropRect.height())
                                .copy(Bitmap.Config.ARGB_8888, true);
                    }
                    cropRect.setEmpty();
                } else if (tool == TOOL_TEXT && textPointListener != null) {
                    textPointListener.onTextPoint(event.getX(), event.getY());
                }
                break;
            default:
                break;
        }
        invalidate();
        return true;
    }
}
