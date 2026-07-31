package com.techlabs.apdcl.view.activity;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.techlabs.apdcl.Utils.Config;
import com.google.gson.JsonObject;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Instrumented regression tests for the MapActivity bug-fix pass.
 *
 * These must run on a device/emulator (./gradlew connectedAndroidTest) — MapActivity depends on
 * real Android framework classes (MapView, SearchManager, SharedPreferences via PrefManager) that
 * are not available to plain JVM unit tests, and this project has no Robolectric configured.
 *
 * MapActivity was not designed with test seams (all state is private instance fields), so a few
 * tests use reflection to set up the minimum private state needed to exercise a fixed code path in
 * isolation, rather than driving the whole network/login flow. This is a pragmatic testing choice
 * for legacy code, not a recommendation to keep doing this going forward.
 */
@RunWith(AndroidJUnit4.class)
public class MapActivityBugFixTest {

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = MapActivity.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = MapActivity.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Regression test for fix #5: onClose() used to call adapter.filterData("") unconditionally
     * and crash with a NullPointerException whenever the sidebar adapter had not been created yet
     * (e.g. before the first network response populates it). It must now no-op safely.
     */
    @Test
    public void onClose_doesNotCrash_whenAdapterIsNull() {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MapActivity.class);
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                try {
                    setPrivateField(activity, "adapter", null);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                // Before the fix this threw NullPointerException.
                boolean result = activity.onClose();
                assertEquals(false, result);
            });
        }
    }

    /**
     * Regression test for fix #5: onQueryTextSubmit() had the same unguarded adapter access.
     */
    @Test
    public void onQueryTextSubmit_doesNotCrash_whenAdapterIsNull() {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MapActivity.class);
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                try {
                    setPrivateField(activity, "adapter", null);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                // Before the fix this threw NullPointerException.
                boolean result = activity.onQueryTextSubmit("anything");
                assertEquals(false, result);
            });
        }
    }

    /**
     * Regression test for fix #3: longPressHelper() used
     * Objects.requireNonNull(intent.getStringExtra("Type")) which crashed whenever the launching
     * Intent had no "Type" extra (the normal single-feeder flow). It must now tolerate a null Type.
     */
    @Test
    public void longPressHelper_doesNotCrash_whenTypeExtraIsNull() {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MapActivity.class);
        // Deliberately no "Type" extra.
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                org.osmdroid.util.GeoPoint point = new org.osmdroid.util.GeoPoint(0.0, 0.0);
                // Before the fix this threw NullPointerException.
                boolean result = activity.longPressHelper(point);
                assertEquals(false, result);
            });
        }
    }

    /**
     * Regression test for fix #2: when isEdit is false, longPressHelper() used to show a
     * "Please enable editing" Snackbar and then still fall through into the NSC section-adding
     * logic. It must now return immediately without adding a section point.
     */
    @Test
    public void longPressHelper_doesNotAddSection_whenEditingDisabled() throws Exception {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MapActivity.class);
        intent.putExtra("Type", "NSC");
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                try {
                    setPrivateField(activity, "isEdit", false);
                    // Pre-seed state that the (buggy) NSC branch would have consumed if it ran.
                    setPrivateField(activity, "selectedNodeID", "NODE-1");
                    @SuppressWarnings("unchecked")
                    java.util.List<org.osmdroid.util.GeoPoint> newSectionGeoPointList =
                            (java.util.List<org.osmdroid.util.GeoPoint>) getPrivateField(activity, "newSectionGeoPointList");
                    @SuppressWarnings("unchecked")
                    java.util.List<org.osmdroid.util.GeoPoint> coordinateList =
                            (java.util.List<org.osmdroid.util.GeoPoint>) getPrivateField(activity, "coordinateList");
                    newSectionGeoPointList.add(new org.osmdroid.util.GeoPoint(1.0, 1.0));
                    coordinateList.add(new org.osmdroid.util.GeoPoint(1.0, 1.0));

                    int sizeBefore = newSectionGeoPointList.size();
                    activity.longPressHelper(new org.osmdroid.util.GeoPoint(2.0, 2.0));
                    int sizeAfter = newSectionGeoPointList.size();

                    // Before the fix, this long-press would still append a point even with editing
                    // disabled, because execution fell through past the edit-lock branch.
                    assertEquals("longPressHelper must not mutate section state while isEdit is false",
                            sizeBefore, sizeAfter);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    /**
     * Regression test for fix #4: onJsonObjectReceived() used to set
     * Config.isShortCircuit = jsonObject2.getBoolean("isLoadFlow") (copy-paste of the isLoadFlow
     * line) instead of clearing it. On the analysis-cancel path it must now always be false.
     */
    @Test
    public void onJsonObjectReceived_clearsShortCircuitFlag_onCancel() throws Exception {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MapActivity.class);
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                try {
                    // onJsonObjectReceived() unconditionally calls loadFlow.dismiss() first, so a
                    // DialogFragment must be present; it is not required to be shown for this test.
                    com.techlabs.apdcl.view.fragment.LoadFlow fakeLoadFlow =
                            new com.techlabs.apdcl.view.fragment.LoadFlow(activity);
                    setPrivateField(activity, "loadFlow", fakeLoadFlow);

                    // Force a known "dirty" starting value so we can prove it gets cleared, not
                    // just left at its default.
                    Config.isShortCircuit = true;

                    JsonObject cancelPayload = new JsonObject();
                    cancelPayload.addProperty("isLoadFlow", false);

                    activity.onJsonObjectReceived(cancelPayload, new JsonObject(), java.util.Collections.emptyList());

                    assertTrue("Config.isShortCircuit must be cleared on analysis cancel, not copied from isLoadFlow",
                            !Config.isShortCircuit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
