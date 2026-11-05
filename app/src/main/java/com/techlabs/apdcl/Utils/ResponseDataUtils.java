package com.techlabs.apdcl.Utils;

import static java.lang.Math.atan2;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.util.Log;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;

import org.osmdroid.bonuspack.kml.KmlFeature;
import org.osmdroid.bonuspack.kml.KmlLineString;
import org.osmdroid.bonuspack.kml.KmlPlacemark;
import org.osmdroid.bonuspack.kml.KmlPoint;
import org.osmdroid.bonuspack.kml.KmlPolygon;
import org.osmdroid.bonuspack.kml.KmlTrack;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Overlay;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.Polyline;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ResponseDataUtils {

    public static ArrayList<String> NetworkList = new ArrayList<>();

    public static boolean checkInternetConnectionAndInternetAccess(Context ctx) {
        if (ctx == null) return false;
        ConnectivityManager connectivityManager = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return false;
        Network activeNetwork = connectivityManager.getActiveNetwork();
        NetworkCapabilities capabilities = activeNetwork != null ? connectivityManager.getNetworkCapabilities(activeNetwork) : null;
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    public static double calculateAngles(double startPointX, double startPointY, double endPointX, double endPointY) {
        double deltaX = endPointX - startPointX;
        double deltaY = endPointY - startPointY;
        double angleRadians = atan2(deltaY, deltaX);
        double angleDegrees = Math.toDegrees(angleRadians);
        if (angleDegrees < 0) {
            angleDegrees += 360;
        }
        return angleDegrees;
    }

    public static Bitmap addPaddingToBitmap(Bitmap originalBitmap, int leftPadding, int rightPadding) {
        int newWidth = originalBitmap.getWidth() + leftPadding + rightPadding;
        int newHeight = originalBitmap.getHeight();
        Bitmap paddedBitmap = Bitmap.createBitmap(newWidth, newHeight, originalBitmap.getConfig());
        Canvas canvas = new Canvas(paddedBitmap);
        canvas.drawBitmap(originalBitmap, leftPadding, 0, null);
        return paddedBitmap;
    }

    public static double CalculateAng(double fromX, double toX, double fromY, double toY) {
        double deltaLongitude = Double.valueOf(fromX) - Double.valueOf(toX);
        double deltaLatitude = Double.valueOf(fromY) - Double.valueOf(toY);
        double angleRadians = atan2(deltaLongitude, deltaLatitude);
        double angleDegrees = Math.toDegrees(angleRadians);
        double adjustedAngle = angleDegrees;
        return adjustedAngle;
    }

    public static double calculate(double startPointX, double startPointY, double endPointX, double endPointY) {
        double deltaX = endPointX - startPointX;
        double deltaY = endPointY - startPointY;
        double angleRadians = atan2(deltaY, deltaX);
        double angleDegrees = Math.toDegrees(angleRadians);
        if (angleDegrees < 0) {
            angleDegrees += 360;
        }
        return angleDegrees;
    }

    private static final LruCache<Drawable.ConstantState, Bitmap> sDrawableBitmapCache = new LruCache<>(64);

    public static Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable == null) return null;
        if (drawable instanceof BitmapDrawable) {
            Bitmap bm = ((BitmapDrawable) drawable).getBitmap();
            if (bm != null && !bm.isRecycled()) {
                return bm;
            }
        }
        Drawable.ConstantState state = drawable.getConstantState();
        if (state != null) {
            Bitmap cached = sDrawableBitmapCache.get(state);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
        }
        int width = Math.max(1, drawable.getIntrinsicWidth());
        int height = Math.max(1, drawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.argb(1, 0, 0, 0));
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        if (state != null) {
            sDrawableBitmapCache.put(state, bitmap);
        }
        return bitmap;
    }

    public static Bitmap changeBitmapColor(Bitmap sourceBitmap, int color) {
        Bitmap resultBitmap = Bitmap.createBitmap(sourceBitmap.getWidth(), sourceBitmap.getHeight(), sourceBitmap.getConfig());
        Canvas canvas = new Canvas(resultBitmap);
        Paint paint = new Paint();
        ColorFilter filter = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
        paint.setColorFilter(filter);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(sourceBitmap, 0, 0, paint);
        return resultBitmap;
    }

    public static Bitmap changeBgTransparentBitmapColor(Bitmap sourceBitmap, int color) {
        Bitmap resultBitmap = Bitmap.createBitmap(sourceBitmap.getWidth(), sourceBitmap.getHeight(), sourceBitmap.getConfig());
        Canvas canvas = new Canvas(resultBitmap);
        Paint paint = new Paint();
        ColorFilter filter = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
        paint.setColorFilter(filter);
        canvas.drawColor(Color.argb(1, 0, 0, 0));
        canvas.drawText("", 2, 2, paint);
        canvas.drawBitmap(sourceBitmap, 0, 0, paint);
        return resultBitmap;
    }

    public static Bitmap changeSourceColor(Bitmap sourceBitmap, int color) {
        Bitmap resultBitmap = Bitmap.createBitmap(sourceBitmap.getWidth(), sourceBitmap.getHeight(), sourceBitmap.getConfig());
        Canvas canvas = new Canvas(resultBitmap);
        Paint paint = new Paint();
        ColorFilter filter = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
        paint.setColorFilter(filter);
        canvas.drawBitmap(sourceBitmap, 0, 0, paint);
        return resultBitmap;
    }

    public static String formatDateTime(String inputDateTime) {

        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a", Locale.ENGLISH);

        LocalDateTime dateTime = LocalDateTime.parse(inputDateTime, inputFormatter);

        return dateTime.format(outputFormatter).toLowerCase();
    }

    public static double getSafeDouble(JsonObject obj, String key) {
        try {
            if (obj != null && obj.has(key) && !obj.get(key).isJsonNull()) {
                return obj.get(key).getAsDouble();
            }
        } catch (Exception ignored) {
        }
        return 0.0;
    }



    public static Bitmap addPaddingFeaturesToBitmap(Bitmap originalBitmap, int leftPadding, int topPadding, int rightPadding, int bottomPadding) {
        int newWidth = originalBitmap.getWidth() + leftPadding + rightPadding;
        int newHeight = originalBitmap.getHeight() + topPadding + bottomPadding;

        Bitmap paddedBitmap = Bitmap.createBitmap(newWidth, newHeight, originalBitmap.getConfig());
        Canvas canvas = new Canvas(paddedBitmap);

        canvas.drawBitmap(originalBitmap, leftPadding, topPadding, null);

        return paddedBitmap;
    }

    public static void setStatusBarTransparent(AppCompatActivity activity) {
        Window window = activity.getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decorView = window.getDecorView();
        decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        window.setStatusBarColor(Color.parseColor("#183883"));
    }

    public static float calculateTotalDistance(List<GeoPoint> geoPoints) {
        float totalDistance = 0f;

        for (int i = 0; i < geoPoints.size() - 1; i++) {
            GeoPoint start = geoPoints.get(i);
            GeoPoint end = geoPoints.get(i + 1);

            float[] result = new float[1];
            Location.distanceBetween(
                    start.getLatitude(), start.getLongitude(),
                    end.getLatitude(), end.getLongitude(),
                    result
            );

            totalDistance += result[0];
        }

        return totalDistance;
    }

    public static int safeParseInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            String lower = value.trim().toLowerCase(java.util.Locale.US);
            if (lower.contains("cabel") || lower.contains("cable") || lower.equals("1")) {
                return 1;
            } else if (lower.contains("overhead") || lower.equals("2")) {
                return 2;
            } else if (lower.contains("unbalance") || lower.equals("23")) {
                return 23;
            } else if (lower.contains("transformer") || lower.equals("5")) {
                return 5;
            } else if (lower.contains("fuse") || lower.equals("14")) {
                return 14;
            } else if (lower.contains("switch") || lower.equals("13")) {
                return 13;
            } else if (lower.contains("breaker") || lower.equals("8")) {
                return 8;
            } else if (lower.contains("spotload") || lower.equals("20")) {
                return 20;
            } else if (lower.contains("capacitor") || lower.contains("shunt") || lower.equals("17")) {
                return 17;
            }
            return 0;
        }
    }

    public static void showSnackbar(View view, Context context, String message) {
        View target = view != null && view.isAttachedToWindow() ? view
                : context instanceof Activity ? ((Activity) context).findViewById(android.R.id.content) : null;
        if (target != null) {
            Snackbar.make(target, message != null ? message : "", Snackbar.LENGTH_LONG).show();
        }
    }

    /** Sizes the analysis ViewPager2 to the content of the page at position, up to 60% of the screen. */
    public static void fitPagerToPage(androidx.viewpager2.widget.ViewPager2 pager, int position) {
        androidx.recyclerview.widget.RecyclerView.ViewHolder holder =
                ((androidx.recyclerview.widget.RecyclerView) pager.getChildAt(0)).findViewHolderForAdapterPosition(position);
        if (holder == null || pager.getWidth() == 0) return;
        holder.itemView.measure(View.MeasureSpec.makeMeasureSpec(pager.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int height = Math.min(holder.itemView.getMeasuredHeight(), (int) (pager.getResources().getDisplayMetrics().heightPixels * 0.6f));
        android.view.ViewGroup.LayoutParams params = pager.getLayoutParams();
        if (height > 0 && params.height != height) {
            params.height = height;
            pager.setLayoutParams(params);
        }
    }


    public static abstract class BaseKmlStyler implements KmlFeature.Styler {
        @Override
        public void onLineString(Polyline polyline, KmlPlacemark kmlPlacemark, KmlLineString kmlLineString) {
        }

        @Override
        public void onPoint(Marker marker, KmlPlacemark kmlPlacemark, KmlPoint kmlPoint) {
        }

        @Override
        public void onPolygon(Polygon polygon, KmlPlacemark kmlPlacemark, KmlPolygon kmlPolygon) {
        }

        @Override
        public void onTrack(Polyline polyline, KmlPlacemark kmlPlacemark, KmlTrack kmlTrack) {
        }

        @Override
        public void onFeature(Overlay overlay, KmlFeature kmlFeature) {
        }
    }

}
