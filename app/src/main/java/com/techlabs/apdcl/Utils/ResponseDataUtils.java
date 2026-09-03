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
import android.net.NetworkInfo;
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

    public static final HashMap<String, String> SXST_MAP = new HashMap<>();
    public static ArrayList<String> NetworkList = new ArrayList<>();
    private static boolean isExpandable = false;

    public static boolean checkInternetConnectionAndInternetAccess(Context ctx) {
        boolean InternetAccess;
        ConnectivityManager connectivityManager = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifi = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        NetworkInfo network = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        if (network != null && wifi.isConnected()) {
            InternetAccess = true;
        } else InternetAccess = network != null && network.isConnected();
        return InternetAccess;
    }

    public static boolean isExpandable() {
        return isExpandable;
    }

    public static void setExpandable(boolean expandable) {
        isExpandable = expandable;
    }

    public static Bitmap RotateMyBitmap(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    public static void hideSoftKeyboard(Activity activity) {
        InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (inputMethodManager.isAcceptingText()) {
            inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        }
    }

    public static double CalculateAngel(double fromX, double fromY, double toX, double toY) {
        double deltaX = fromX - toX;
        double deltaY = fromY - toY;
        double rad = atan2(deltaY, deltaX) * 180.0 / Math.PI;
        Log.d("Angelse", String.valueOf(rad));
        return -rad;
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

    public static double calgles(double fx, double fy, double tx, double ty) {
        double cx = fx;
        double cy = fy;
        double ex = tx;
        double ey = ty;
        double dy = ey - cy;
        double dx = ex - cx;
        double theta = (Math.atan2(dy, dx) * 180.0) / Math.PI;
        return -theta;
    }

    public static Bitmap addPaddingToBitmap(Bitmap originalBitmap, int leftPadding, int rightPadding) {
        int newWidth = originalBitmap.getWidth() + leftPadding + rightPadding;
        int newHeight = originalBitmap.getHeight();
        Bitmap paddedBitmap = Bitmap.createBitmap(newWidth, newHeight, originalBitmap.getConfig());
        Canvas canvas = new Canvas(paddedBitmap);
        canvas.drawBitmap(originalBitmap, leftPadding, 0, null);
        return paddedBitmap;
    }

    public static Bitmap DecreaseBitmap(Bitmap originalBitmap) {
        int width = originalBitmap.getWidth();
        int height = originalBitmap.getHeight();
        int newWidth = width / 2; // Half the width
        int newHeight = height / 2; // Half the height
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, false);
        return resizedBitmap;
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

    public static Drawable createMarkerDrawable(Context context, String text) {
        final Typeface typ = ResourcesCompat.getFont(context, R.font.myfonts);
        Paint paint = new Paint();
        paint.setTextSize(24);
        paint.setColor(Color.BLACK);
        Rect bounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), bounds);
        Bitmap bitmap = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawText(text, bounds.left, -bounds.top, paint);
        return new BitmapDrawable(context.getResources(), bitmap);
    }

    public static Bitmap createMarkerBitmap(Typeface typeface, String text) {
        Paint paint = new Paint();
        paint.setTextSize(18);
        paint.setTypeface(typeface);
        paint.setColor(Color.BLACK);
        float baseline = -paint.ascent();
        int width = (int) (paint.measureText(text) + 0.5f);
        int height = (int) (baseline + paint.descent() + 0.5f);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawText(text, 0, baseline, paint);
        return bitmap;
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

    public static double CalculateSplAngel(double fromX, double toX, double fromY, double toY) {
        double delta_y = fromY - toY;
        return delta_y;
    }

    public static double calculateBearing(double lat1, double lon1, double lat2, double lon2) {
        lat1 = Math.toRadians(lat1);
        lon1 = Math.toRadians(lon1);
        lat2 = Math.toRadians(lat2);
        lon2 = Math.toRadians(lon2);
        double deltaLon = lon2 - lon1;
        double y = Math.sin(deltaLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(deltaLon);
        double angle = Math.toDegrees(Math.atan2(y, x));
        angle = (angle + 360) % 360; // Normalize to 0-360 degrees
        return angle;
    }

    public static int getPixelColor(Bitmap bitmap, int x, int y) {
        if (x < 0 || x >= bitmap.getWidth() || y < 0 || y >= bitmap.getHeight()) {
            return 0;
        }
        return bitmap.getPixel(x, y);
    }

    public static String getHexsColor(Bitmap bitmap, int x, int y) {
        if (x < 0 || x >= bitmap.getWidth() || y < 0 || y >= bitmap.getHeight()) {
            return "";
        }

        int pixelColor = bitmap.getPixel(x, y);

        return String.format("#%06X", (0xFFFFFF & pixelColor));
    }

    public static float calculateBearings(double startLat, double startLng, double endLat, double endLng) {
        Location startLocation = new Location("start");
        startLocation.setLatitude(startLat);
        startLocation.setLongitude(startLng);
        Location endLocation = new Location("end");
        endLocation.setLatitude(endLat);
        endLocation.setLongitude(endLng);
        return startLocation.bearingTo(endLocation);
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

        // Input format
        DateTimeFormatter inputFormatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Output format: feb 18, 2025 - 09:30 am
        DateTimeFormatter outputFormatter =
                DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a", Locale.ENGLISH);

        LocalDateTime dateTime =
                LocalDateTime.parse(inputDateTime, inputFormatter);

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

    public static String getSafeDoubleString(JsonObject obj, String key) {
        double val = getSafeDouble(obj, key);
        if (val == 0.0) {
            return "00";
        }
        if (val == (long) val) {
            return String.valueOf((long) val);
        }
        return String.valueOf(val);
    }


    public static Bitmap addPaddingFeaturesToBitmap(Bitmap originalBitmap, int leftPadding, int topPadding, int rightPadding, int bottomPadding) {
        // 1. Calculate the new dimensions including all four sides of padding
        int newWidth = originalBitmap.getWidth() + leftPadding + rightPadding;
        int newHeight = originalBitmap.getHeight() + topPadding + bottomPadding;

        // 2. Create the new blank bitmap with the expanded dimensions
        Bitmap paddedBitmap = Bitmap.createBitmap(newWidth, newHeight, originalBitmap.getConfig());
        Canvas canvas = new Canvas(paddedBitmap);

        // 3. Draw the original bitmap onto the canvas, offset by the left and top padding
        canvas.drawBitmap(originalBitmap, leftPadding, topPadding, null);

        return paddedBitmap;
    }

    public static void setStatusBarTransparent(AppCompatActivity activity) {
        Window window = activity.getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decorView = window.getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );
        window.setStatusBarColor(Color.parseColor("#183883"));
    }

    public static String formatToZeroDot(double value) {
        int intValue = (int) value;   // decimal remove
        return String.format("0.%02d", intValue);
    }

    // KW → KVA
    public static double kwToKva(double kw, double pf) {
        if (pf <= 0) return 0;
        //return kw / 0.pf;
        return kw / pf;
    }

    // KVA → KW
    public static double kvaToKw(double kva, double pf) {
        //return kva * 0.pf;
        return kva * pf;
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

    public static Snackbar showCustomPillSnackbar(View rootView, String message) {

        // 1. Create a standard Snackbar
        Snackbar snackbar = Snackbar.make(rootView, "", Snackbar.LENGTH_INDEFINITE);
        ViewGroup snackbarView = (ViewGroup) snackbar.getView();

        // 2. Force the Snackbar container to shrink and center
        ViewGroup.LayoutParams layoutParams = snackbarView.getLayoutParams();
        if (layoutParams instanceof CoordinatorLayout.LayoutParams) {
            CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) layoutParams;
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM;
            params.setMargins(0, 0, 0, 100);
            snackbarView.setLayoutParams(params);
        } else if (layoutParams instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) layoutParams;
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM;
            params.setMargins(0, 0, 0, 100);
            snackbarView.setLayoutParams(params);
        }

        // 3. Hide the default Snackbar background and text
        snackbarView.setBackgroundColor(Color.TRANSPARENT);
        snackbarView.setPadding(0, 0, 0, 0);
        TextView defaultText = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
        if (defaultText != null) {
            defaultText.setVisibility(View.INVISIBLE);
        }

        // 4. Inflate our custom pill layout
        LayoutInflater inflater = LayoutInflater.from(rootView.getContext());
        View customView = inflater.inflate(R.layout.layout_custom_snackbar, null);

       /* // 5. Set the custom message dynamically
        TextView customText = customView.findViewById(R.id.custom_snackbar_text);
        if (customText != null && message != null) {
            customText.setText(message);
        }*/

        // 6. Find the dot view and apply the blink animation
        View blinkingDot = customView.findViewById(R.id.blinking_dot);
        if (blinkingDot != null) {
            Animation blinkAnimation = new AlphaAnimation(0.1f, 1.0f);
            blinkAnimation.setDuration(600);
            blinkAnimation.setRepeatMode(Animation.REVERSE);
            blinkAnimation.setRepeatCount(Animation.INFINITE);
            blinkingDot.startAnimation(blinkAnimation);
        }

        // 7. Add custom view to the Snackbar and show it
        snackbarView.addView(customView, 0);
        snackbar.show();

        // 8. Return the snackbar so it can be closed later!
        return snackbar;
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
