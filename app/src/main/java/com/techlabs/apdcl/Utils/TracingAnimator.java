package com.techlabs.apdcl.Utils;

import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class TracingAnimator {

    private static final double NEAR_POINT_EPS_DEG = 0.00005;
    // private static final String TRACE_COLOR = "#F26B21";
    public static final String UPSTREAM_COLOR = "#D500F9"; // magenta, blue is the colour of the lines
    public static final String DOWNSTREAM_COLOR = "#F26B21"; // orange
    private static final float TRACE_WIDTH_DP = 5f;
    private static final float DASH_ON_DP = 11f;
    private static final float DASH_OFF_DP = 10f;
    private static final long FRAME_MS = 16L;
    private static final float DASH_TRAVEL_DP = 84f;
    private static final long DASH_CYCLE_MS = 700L;

    private static class TracedSegment {
        final Polyline overlayLine;
        final boolean isReversed;

        TracedSegment(Polyline overlayLine, boolean isReversed) {
            this.overlayLine = overlayLine;
            this.isReversed = isReversed;
        }
    }

    private final MapView mapView;
    private final List<TracedSegment> activeTracedSegments = new ArrayList<>();
    private final Handler tracingAnimationHandler = new Handler(Looper.getMainLooper());
    private final float density;
    private final float dashOnPx;
    private final float dashOffPx;
    private final float dashPeriodPx;
    private final float phaseStepPx;
    private float tracingPhase = 0f;
    private boolean isTracingAnimRunning = false;

    private final Runnable tracingAnimationRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isTracingAnimRunning || activeTracedSegments.isEmpty()) {
                return;
            }

            tracingPhase -= phaseStepPx;
            if (tracingPhase <= -dashPeriodPx) {
                tracingPhase += dashPeriodPx;
            }

            DashPathEffect normalEffect = new DashPathEffect(new float[]{dashOnPx, dashOffPx}, tracingPhase);
            DashPathEffect reversedEffect = new DashPathEffect(new float[]{dashOnPx, dashOffPx}, -tracingPhase);

            for (int i = 0; i < activeTracedSegments.size(); i++) {
                TracedSegment seg = activeTracedSegments.get(i);
                if (seg != null && seg.overlayLine != null && seg.overlayLine.getOutlinePaint() != null) {
                    seg.overlayLine.getOutlinePaint().setPathEffect(seg.isReversed ? reversedEffect : normalEffect);
                }
            }

            if (mapView != null) {
                mapView.postInvalidate();
            }

            tracingAnimationHandler.postDelayed(this, FRAME_MS);
        }
    };

    public TracingAnimator(MapView mapView) {
        this.mapView = mapView;
        this.density = mapView != null
                ? mapView.getContext().getResources().getDisplayMetrics().density
                : 1f;
        this.dashOnPx = DASH_ON_DP * density;
        this.dashOffPx = DASH_OFF_DP * density;
        this.dashPeriodPx = dashOnPx + dashOffPx;
        this.phaseStepPx = DASH_TRAVEL_DP * density * FRAME_MS / DASH_CYCLE_MS;
    }

    public void start(List<String> sectionIds, String traceColor, Function<String, Polyline> sectionResolver) {
        stop();
        if (sectionIds == null || sectionIds.isEmpty() || sectionResolver == null) return;

        activeTracedSegments.clear();
        tracingPhase = 0f;

        List<Polyline> polylines = new ArrayList<>();
        List<GeoPoint> startPoints = new ArrayList<>();
        List<GeoPoint> endPoints = new ArrayList<>();

        for (String secId : sectionIds) {
            if (secId == null || secId.isEmpty()) continue;

            Polyline poly = sectionResolver.apply(secId);
            if (poly == null) continue;

            List<GeoPoint> points = poly.getActualPoints();
            if (points == null || points.isEmpty()) continue;

            boolean already = false;
            for (Polyline p : polylines) {
                if (p == poly) {
                    already = true;
                    break;
                }
            }
            if (already) continue;

            polylines.add(poly);
            startPoints.add(points.get(0));
            endPoints.add(points.get(points.size() - 1));
        }

        GeoPoint anchor = findRootAnchor(startPoints, endPoints);
        boolean[] isReversedArr = resolveDirections(anchor, startPoints, endPoints);

        for (int i = 0; i < polylines.size(); i++) {
            Polyline poly = polylines.get(i);


            Polyline overlayLine = new Polyline(mapView, true);
            overlayLine.setPoints(new ArrayList<>(poly.getActualPoints()));
            Paint tracePaint = overlayLine.getOutlinePaint();
            tracePaint.setColor(Color.parseColor(traceColor));
            tracePaint.setAlpha(255);
            tracePaint.setStrokeWidth(TRACE_WIDTH_DP * density);
            tracePaint.setStrokeCap(Paint.Cap.BUTT);
            tracePaint.setStrokeJoin(Paint.Join.ROUND);
            overlayLine.setInfoWindow(null);
            if (mapView != null) {
                // appended last so the trace draws on top of every other overlay
                mapView.getOverlays().add(overlayLine);
            }

            activeTracedSegments.add(new TracedSegment(overlayLine, isReversedArr[i]));
        }

        if (!activeTracedSegments.isEmpty()) {
            isTracingAnimRunning = true;
            tracingAnimationHandler.post(tracingAnimationRunnable);
        }
    }

    /**
     * The tapped node is the one endpoint in the whole traced set that never touches another
     * section's endpoint — every junction/far-end point is shared by 2+ sections, but the node
     * itself is where the trace stops going "inward". Found purely from geometry, so it works
     * regardless of what ID format the tapped device happens to report.
     */
    private GeoPoint findRootAnchor(List<GeoPoint> startPoints, List<GeoPoint> endPoints) {
        int n = startPoints.size();
        for (int i = 0; i < n; i++) {
            GeoPoint s = startPoints.get(i);
            if (!matchesAnyOtherEndpoint(s, i, startPoints, endPoints)) {
                return s;
            }
            GeoPoint e = endPoints.get(i);
            if (!matchesAnyOtherEndpoint(e, i, startPoints, endPoints)) {
                return e;
            }
        }
        return n > 0 ? startPoints.get(0) : null;
    }

    private boolean matchesAnyOtherEndpoint(GeoPoint point, int skipIndex, List<GeoPoint> startPoints, List<GeoPoint> endPoints) {
        for (int j = 0; j < startPoints.size(); j++) {
            if (j == skipIndex) continue;
            if (distance(point, startPoints.get(j)) < NEAR_POINT_EPS_DEG) return true;
            if (distance(point, endPoints.get(j)) < NEAR_POINT_EPS_DEG) return true;
        }
        return false;
    }

    /**
     * Walks the traced sections outward from the tapped node (BFS over shared endpoints),
     * so branching/junctions resolve correctly instead of relying on list order or a single
     * raw distance-to-anchor comparison.
     */
    private boolean[] resolveDirections(GeoPoint anchor, List<GeoPoint> startPoints, List<GeoPoint> endPoints) {
        int n = startPoints.size();
        boolean[] isReversed = new boolean[n];
        boolean[] resolved = new boolean[n];
        int resolvedCount = 0;

        List<GeoPoint> frontier = new ArrayList<>();
        if (anchor != null) {
            frontier.add(anchor);
        }

        while (resolvedCount < n && !frontier.isEmpty()) {
            List<GeoPoint> nextFrontier = new ArrayList<>();
            boolean progress = false;

            for (int i = 0; i < n; i++) {
                if (resolved[i]) continue;

                boolean startNear = isNearAny(startPoints.get(i), frontier);
                boolean endNear = isNearAny(endPoints.get(i), frontier);

                if (startNear && !endNear) {
                    isReversed[i] = false;
                    nextFrontier.add(endPoints.get(i));
                } else if (endNear && !startNear) {
                    isReversed[i] = true;
                    nextFrontier.add(startPoints.get(i));
                } else if (startNear && endNear) {
                    isReversed[i] = false;
                } else {
                    continue;
                }

                resolved[i] = true;
                resolvedCount++;
                progress = true;
            }

            if (!progress) break;
            frontier = nextFrontier;
        }


        if (anchor != null) {
            for (int i = 0; i < n; i++) {
                if (!resolved[i]) {
                    double distToStart = distance(startPoints.get(i), anchor);
                    double distToEnd = distance(endPoints.get(i), anchor);
                    isReversed[i] = distToEnd < distToStart;
                }
            }
        }

        return isReversed;
    }

    private boolean isNearAny(GeoPoint point, List<GeoPoint> points) {
        for (GeoPoint p : points) {
            if (distance(point, p) < NEAR_POINT_EPS_DEG) return true;
        }
        return false;
    }

    private double distance(GeoPoint a, GeoPoint b) {
        return Math.hypot(a.getLatitude() - b.getLatitude(), a.getLongitude() - b.getLongitude());
    }

    public void stop() {
        isTracingAnimRunning = false;
        tracingAnimationHandler.removeCallbacks(tracingAnimationRunnable);

        if (!activeTracedSegments.isEmpty()) {
            for (int i = 0; i < activeTracedSegments.size(); i++) {
                TracedSegment seg = activeTracedSegments.get(i);
                if (seg != null && seg.overlayLine != null && mapView != null) {
                    mapView.getOverlays().remove(seg.overlayLine);
                }
            }
            activeTracedSegments.clear();
        }
        if (mapView != null) {
            mapView.postInvalidate();
        }
    }
}
