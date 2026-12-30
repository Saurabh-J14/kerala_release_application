package com.techlabs.apdcl.View.Fragment;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.View.Activity.MapActivity;
import com.techlabs.apdcl.Utils.LoadFlowArgument;
import com.techlabs.apdcl.Adapters.Analysis.LoadFlowViewPagerAdapter;
import com.techlabs.apdcl.View.Fragment.LoadFlowTabs.ControlsFragment;
import com.techlabs.apdcl.View.Fragment.LoadFlowTabs.LoadingLimitsFragment;
import com.techlabs.apdcl.View.Fragment.LoadFlowTabs.NetworksFragment;
import com.techlabs.apdcl.View.Fragment.LoadFlowTabs.ParametersFragment;
import com.techlabs.apdcl.View.Fragment.LoadFlowTabs.VoltageLimitsFragment;

import java.util.ArrayList;
import java.util.List;

public class LoadFlow extends BottomSheetDialogFragment {

    private BottomSheetDialog dialog;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private View root;
    private TabLayout tabLayout;
    private TextView btnRun;
    private TextView btnCancel;
    private LoadFlowArgument mListener;
    private ViewPager2 viewPager2;
    private LoadFlowViewPagerAdapter adapter;
   private ParametersFragment parametersFragment;
   private NetworksFragment networksFragment;
   private ControlsFragment controlsFragment;
   private LoadingLimitsFragment loadingLimitsFragment;
   private VoltageLimitsFragment voltageLimitsFragment;
    private final String[] Configuration = {"DEFAULT"};

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.load_flow_layout, container, false);
        return root;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            mListener = (LoadFlowArgument) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context + " must implement LoadFlowArgument");
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Android restored the app from the background: close the sheet, its tabs cannot be rebuilt here
        if (savedInstanceState != null) {
            dismissAllowingStateLoss();
            return;
        }
        bottomSheetBehavior = BottomSheetBehavior.from((View) view.getParent());
        bottomSheetBehavior.setSkipCollapsed(true);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);

        Spinner spinner = dialog.findViewById(R.id.configuration);

        ArrayAdapter<String> calculationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, Configuration);
        assert spinner != null;
        spinner.setAdapter(calculationAdapters);

        Bundle bundle = this.getArguments();

        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_HALF_EXPANDED + 5) {

                } else if (newState == BottomSheetBehavior.PEEK_HEIGHT_AUTO) {

                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {

            }
        });

        tabLayout = dialog.findViewById(R.id.tab_layout);
        viewPager2 = dialog.findViewById(R.id.view_pager);
        btnRun = dialog.findViewById(R.id.runBtn);
        btnCancel = dialog.findViewById(R.id.cancelBtn);
        tabLayout.addTab(tabLayout.newTab().setText("Parameters"));
        tabLayout.addTab(tabLayout.newTab().setText("Networks"));
        tabLayout.addTab(tabLayout.newTab().setText("Controls"));
        tabLayout.addTab(tabLayout.newTab().setText("Loading Limits"));
        tabLayout.addTab(tabLayout.newTab().setText("Voltage Limits"));
        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();

        if (bundle != null) {
            List<String> list = new ArrayList<>();
            if (bundle.get("Network") != null) {
                list = new ArrayList<String>((ArrayList<String>) bundle.get("Network"));
            }
            adapter = new LoadFlowViewPagerAdapter(fragmentManager, getLifecycle(), list);
            viewPager2.setAdapter(adapter);
            viewPager2.setOffscreenPageLimit(4);
            viewPager2.post(() -> adapter.notifyDataSetChanged());
            viewPager2.postDelayed(() -> ResponseDataUtils.fitPagerToPage(viewPager2, viewPager2.getCurrentItem()), 300);
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager2.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                tabLayout.selectTab(tabLayout.getTabAt(position));
                viewPager2.postDelayed(() -> ResponseDataUtils.fitPagerToPage(viewPager2, position), 150);
            }
        });

        btnRun.setOnClickListener(view1 -> {
            parametersFragment = adapter.getParametersFragment();
            networksFragment = adapter.getNetworksFragment();
            controlsFragment = adapter.getControlsFragment();
            loadingLimitsFragment = adapter.getLoadingLimitsFragment();
            voltageLimitsFragment = adapter.getVoltageLimitsFragment();
            if (networksFragment == null || !networksFragment.hasValidData()) {
                Snackbar.make(view1, "Please select the feeder!", Snackbar.LENGTH_LONG).show();
                return;
            }
            if (parametersFragment == null || parametersFragment.getView() == null || controlsFragment == null || controlsFragment.getView() == null) return;
            parametersFragment.sendJsonObjectToActivity((jsonObject, dashBoardJsonObject, list) ->
                    networksFragment.sendJsonObjectToActivity((networkJson, networkDashBoardJson, selectedNetworks) ->
                            controlsFragment.sendJsonObjectToActivity((controlJson, controlDashBoardJson, controlList) -> {
                                jsonObject.add("NetworkId", networkJson.get("NetworkId"));
                                JsonObject loadflowParams = jsonObject.getAsJsonObject("LoadflowParams");
                                jsonObject.add("TransformerTapOperationMode", controlJson.get("TransformerTapOperationMode"));
                                loadflowParams.add("EquipmentStatusParameters", new JsonObject());
                                for (String key : controlJson.getAsJsonObject("LoadflowParams").keySet()) {
                                    if (key.endsWith("Status")) {
                                        loadflowParams.add(key, controlJson.getAsJsonObject("LoadflowParams").get(key));
                                        loadflowParams.getAsJsonObject("EquipmentStatusParameters").add(key, controlJson.getAsJsonObject("LoadflowParams").get(key));
                                    }
                                }
                                if (loadingLimitsFragment != null && loadingLimitsFragment.getView() != null) {
                                    loadingLimitsFragment.sendJsonObjectToActivity((limitJson, limitDashBoardJson, limitList) -> {
                                        jsonObject.add("EquipmentRatings", limitJson.get("EquipmentRatings"));
                                        jsonObject.add("ProtectiveDeviceRatings", limitJson.get("ProtectiveDeviceRatings"));
                                        loadflowParams.add("ApplyLoadingLimitsFactors", limitJson.getAsJsonObject("LoadflowParams").get("ApplyLoadingLimitsFactors"));
                                        loadflowParams.add("LoadingLimits", limitJson.getAsJsonObject("LoadflowParams").get("LoadingLimits"));
                                    });
                                }
                                if (voltageLimitsFragment != null && voltageLimitsFragment.getView() != null) {
                                    voltageLimitsFragment.sendJsonObjectToActivity((limitJson, limitDashBoardJson, limitList) -> {
                                        loadflowParams.add("RatingType", limitJson.getAsJsonObject("LoadflowParams").get("RatingType"));
                                        loadflowParams.add("UseGlobalVoltageLimits", limitJson.getAsJsonObject("LoadflowParams").get("UseGlobalVoltageLimits"));
                                        loadflowParams.add("VoltageRangeLimits", limitJson.getAsJsonObject("LoadflowParams").get("VoltageRangeLimits"));
                                    });
                                }
                                mListener.onJsonObjectReceived(jsonObject, networkDashBoardJson, selectedNetworks);
                            })));
        });

        btnCancel.setOnClickListener(view1 -> {
            JsonObject jsonObject = new JsonObject();
            JsonObject dashBoardJsonObject = new JsonObject();
            List<String> list = new ArrayList<>();
            jsonObject.addProperty("isLoadFlow", false);
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, list);
            }
        });

        view.findViewById(R.id.shortCircuitChip).setOnClickListener(v -> {
            if (requireActivity() instanceof MapActivity) {
                MapActivity activity = (MapActivity) requireActivity();
                dismiss();
                activity.openShortCircuit();
            }
        });

    }
}
