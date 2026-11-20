package com.techlabs.apdcl.Utils.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

/**
 * RecyclerView that zooms all its pages together, like a PDF reader: pinch to zoom (1x - 4x),
 * drag to pan when zoomed, double-tap to zoom in / back to fit. Vertical scrolling and fling stay
 * with the RecyclerView; touch points are mapped into the unzoomed content.
 */
public class ZoomableRecyclerView extends RecyclerView {

    private static final float MAX_SCALE = 4f;
    private static final float DOUBLE_TAP_SCALE = 2.5f;

    private float scale = 1f;
    private float transX = 0f;
    private float transY = 0f;
    private boolean zoomEnabled = false;
    private boolean pinching = false;

    private final ScaleGestureDetector scaleDetector;
    private final GestureDetector gestureDetector;

    public ZoomableRecyclerView(@NonNull Context context) {
        this(context, null);
    }

    public ZoomableRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {
                zoomTo(scale * detector.getScaleFactor(), detector.getFocusX(), detector.getFocusY());
                return true;
            }
        });
        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onScroll(MotionEvent e1, @NonNull MotionEvent e2, float dx, float dy) {
                if (scale > 1f) {
                    transX -= dx;
                    // Vertical: the list scrolls; only move the zoomed view at the list's ends
                    if ((dy > 0 && !canScrollVertically(1)) || (dy < 0 && !canScrollVertically(-1))) {
                        transY -= dy;
                    }
                    clampTranslation();
                    invalidate();
                }
                return false;
            }

            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                animateZoom(scale > 1.05f ? 1f : DOUBLE_TAP_SCALE, e.getX(), e.getY());
                return true;
            }
        });
    }

    /** Zoom only while a PDF is open (the reports list itself is not zoomable). */
    public void setZoomEnabled(boolean enabled) {
        zoomEnabled = enabled;
        resetZoom();
    }

    public void resetZoom() {
        scale = 1f;
        transX = 0f;
        transY = 0f;
        invalidate();
    }

    private void zoomTo(float newScale, float focusX, float focusY) {
        newScale = Math.max(1f, Math.min(newScale, MAX_SCALE));
        float factor = newScale / scale;
        // Keep the point under the fingers in place
        transX = focusX - (focusX - transX) * factor;
        transY = focusY - (focusY - transY) * factor;
        scale = newScale;
        clampTranslation();
        invalidate();
    }

    private void animateZoom(float target, float focusX, float focusY) {
        ValueAnimator animator = ValueAnimator.ofFloat(scale, target);
        animator.setDuration(220);
        animator.addUpdateListener(a -> zoomTo((float) a.getAnimatedValue(), focusX, focusY));
        animator.start();
    }

    private void clampTranslation() {
        transX = Math.min(0f, Math.max(transX, getWidth() * (1f - scale)));
        transY = Math.min(0f, Math.max(transY, getHeight() * (1f - scale)));
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        // Pages do not handle touch; the list takes every gesture while zoom is on
        return zoomEnabled || super.onInterceptTouchEvent(e);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!zoomEnabled) return super.onTouchEvent(e);

        scaleDetector.onTouchEvent(e);
        gestureDetector.onTouchEvent(e);

        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_POINTER_DOWN && !pinching) {
            // Second finger: stop the list scroll for the rest of this gesture
            pinching = true;
            MotionEvent cancel = MotionEvent.obtain(e);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.onTouchEvent(cancel);
            cancel.recycle();
        }
        if (pinching) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) pinching = false;
            return true;
        }

        // Map the finger into the unzoomed content so scrolling moves at the zoomed speed
        MotionEvent mapped = MotionEvent.obtain(e);
        mapped.setLocation((e.getX() - transX) / scale, (e.getY() - transY) / scale);
        super.onTouchEvent(mapped);
        mapped.recycle();
        return true;
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        canvas.save();
        canvas.translate(transX, transY);
        canvas.scale(scale, scale);
        super.dispatchDraw(canvas);
        canvas.restore();
    }
}
