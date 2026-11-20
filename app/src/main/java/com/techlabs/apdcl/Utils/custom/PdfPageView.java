package com.techlabs.apdcl.Utils.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.pdf.PdfRenderer;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

public class PdfPageView extends View {

    private PdfRenderer.Page page;
    private Bitmap bitmap;
    private float scaleFactor = 1f;
    private float maxScale = 4f;
    private float minScale = 1f;

    private int horizontalInset = 0;
    private static final int RENDER_SCALE = 2;
    private int pageWidth, pageHeight;
    private final android.graphics.Rect pageRect = new android.graphics.Rect();
    private final android.graphics.Paint pagePaint = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);

    public void setHorizontalInset(int px) {
        horizontalInset = px;
    }

    private float translateX = 0f;
    private float translateY = 0f;
    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;

    public PdfPageView(Context context) {
        super(context);
        init(context);
    }

    public PdfPageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());

        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                translateX -= dx;
                translateY -= dy;
                invalidate();
                return true;
            }
        });
    }

    public void setPage(PdfRenderer.Page page) {
        this.page = page;
        renderPage();
        invalidate();
    }

    private void renderPage() {
        if (page == null) return;

        // int viewWidth = getResources().getDisplayMetrics().widthPixels;
        // Leave room for the page margins set in PdfPageAdapter
        int viewWidth = getResources().getDisplayMetrics().widthPixels - 2 * horizontalInset;
        float ratio = (float) page.getHeight() / page.getWidth();
        int viewHeight = (int) (viewWidth * ratio);
        pageWidth = viewWidth;
        pageHeight = viewHeight;

        // bitmap = Bitmap.createBitmap(viewWidth, viewHeight, Bitmap.Config.ARGB_8888);
        // Rendered at 2x so the text stays sharp when ZoomableRecyclerView zooms in
        bitmap = Bitmap.createBitmap(viewWidth * RENDER_SCALE, viewHeight * RENDER_SCALE, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(android.graphics.Color.WHITE); // white paper instead of transparent

        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

        requestLayout();
    }

    /* Backup: per-page zoom (each page zoomed on its own). The whole document zooms in ZoomableRecyclerView now.
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        return true;
    }*/

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (bitmap != null) {
            // setMeasuredDimension(bitmap.getWidth(), bitmap.getHeight());
            setMeasuredDimension(pageWidth, pageHeight);
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (bitmap != null) {
            /* canvas.save();
            canvas.translate(translateX, translateY);
            canvas.scale(scaleFactor, scaleFactor);
            canvas.drawBitmap(bitmap, 0, 0, null);
            canvas.restore(); */
            pageRect.set(0, 0, pageWidth, pageHeight);
            canvas.drawBitmap(bitmap, null, pageRect, pagePaint);
        }
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();

            scaleFactor = Math.max(minScale, Math.min(scaleFactor, maxScale));

            invalidate();
            return true;
        }
    }
}

