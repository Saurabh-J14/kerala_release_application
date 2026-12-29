package com.techlabs.apdcl.view.fragment;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.view.activity.MapActivity;
import com.techlabs.apdcl.Utils.ShortCircuitArgument;
import com.techlabs.apdcl.adapters.analysis.ShortCircuitViewPagerAdapter;
import com.techlabs.apdcl.databinding.ShortCircuitLayoutBinding;

import java.util.ArrayList;
import java.util.List;

public class ShortCircuit extends BottomSheetDialogFragment {
    private Context context;
    private ShortCircuitLayoutBinding binding;
    private BottomSheetDialog dialog;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private ShortCircuitViewPagerAdapter adapter;
    private ShortCircuitCalculation calculationFragment;
    private ShortCircuitNetworks networkFragment;
    private ShortCircuitParameters shortCircuitParameters;
    private ShortCircuitRating shortCircuitRating;
    private ShortCircuitArgument shortCircuitArgument;

    public ShortCircuit(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = ShortCircuitLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            shortCircuitArgument = (ShortCircuitArgument) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement LoadFlowArgument");
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bottomSheetBehavior = BottomSheetBehavior.from((View) view.getParent());
        bottomSheetBehavior.setSkipCollapsed(true);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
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

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Calculation"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Parameters"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Network"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Short Circuit Rating"));
        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();

        if (bundle != null) {
            List<String> list = new ArrayList<String>((ArrayList<String>) bundle.get("Network"));
            adapter = new ShortCircuitViewPagerAdapter(fragmentManager, getLifecycle(), context, list, bundle.getString("Index"), bundle.getString("NodeId"));
            binding.viewPager.setAdapter(adapter);
            binding.viewPager.setOffscreenPageLimit(3);
            binding.viewPager.post(() -> adapter.notifyDataSetChanged());
            binding.viewPager.postDelayed(() -> ResponseDataUtils.fitPagerToPage(binding.viewPager, binding.viewPager.getCurrentItem()), 300);
        }


        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                binding.viewPager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(position));
                binding.execution.setVisibility(View.VISIBLE);
                binding.viewPager.postDelayed(() -> ResponseDataUtils.fitPagerToPage(binding.viewPager, position), 150);
            }
        });

        binding.runBtn.setOnClickListener(v -> {
            calculationFragment = adapter.getCalculationFragment();
            networkFragment = adapter.getShortCircuitNetworks();
            shortCircuitParameters = adapter.getShortCircuitParameter();
            shortCircuitRating = adapter.getShortCircuitRating();
            if (networkFragment == null || !networkFragment.isValid()) {
                Snackbar.make(v, "Please select the feeder!", Snackbar.LENGTH_LONG).show();
                return;
            }
            if (calculationFragment == null || calculationFragment.getView() == null || !calculationFragment.isValid()) return;
            // old: only the open tab was sent for Parameters and Rating, with fixed values for the other one
            // one request from all tabs: calculation, parameters, selected feeders and rating limits
            if (shortCircuitParameters == null || shortCircuitParameters.getView() == null || shortCircuitRating == null || shortCircuitRating.getView() == null) return;
            calculationFragment.SendShortCircuitArguments((jsonObject, list) ->
                    shortCircuitParameters.SendShortCircuitArguments((parameterJson, parameterList) ->
                            shortCircuitRating.SendShortCircuitArguments((ratingJson, ratingList) ->
                                    networkFragment.SendShortCircuitArguments((networkJson, selectedNetworks) -> {
                                        for (String key : new String[]{"Method", "NominalTap", "AImpedence", "SyncGenerator", "WECS", "Photovoltaic"}) {
                                            jsonObject.add(key, parameterJson.get(key));
                                        }
                                        for (String key : new String[]{"LimitCategories", "ConductorDB", "CableDB", "FuseDB", "RecloserDB", "LVCBDB", "BreakerDB",
                                                "SectionalizerDB", "NetworkProtectorDB", "ShuntCapacitorDB", "overvoltage"}) {
                                            jsonObject.add(key, ratingJson.get(key));
                                        }
                                        jsonObject.add("NetworkId", networkJson.get("NetworkId"));
                                        shortCircuitArgument.onShortCircuitArgReceived(jsonObject, selectedNetworks);
                                    }))));
            // ShortCircuitArgument runOnce = (jsonObject, list) ->
                    // calculationFragment.SendShortCircuitArguments((calculationJson, calculationList) ->
                            // networkFragment.SendShortCircuitArguments((networkJson, selectedNetworks) -> {
                                // for (String key : new String[]{"Calculate", "LocationType", "DeviceNumber", "FaultPosition", "FaultType", "FaultPhase"}) {
                                    // if (calculationJson.has(key)) jsonObject.add(key, calculationJson.get(key));
                                // }
                                // jsonObject.add("NetworkId", networkJson.get("NetworkId"));
                                // shortCircuitArgument.onShortCircuitArgReceived(jsonObject, selectedNetworks);
                            // }));
            // int onTab = binding.tabLayout.getSelectedTabPosition();
            // switch (onTab){
                // case 0:
                    // calculationFragment.SendShortCircuitArguments(runOnce);
                    // break;
                // case 1:
                    // if(shortCircuitParameters !=null){
                        // shortCircuitParameters.SendShortCircuitArguments(runOnce);
                    // }
                    // break;
                // case 2:
                    // networkFragment.SendShortCircuitArguments(runOnce);
                    // break;
                // case 3:
                    // if(shortCircuitRating !=null){
                        // shortCircuitRating.SendShortCircuitArguments(runOnce);
                    // }
                    // break;
            // }
        });

        binding.cancelBtn.setOnClickListener(v -> {
            JsonObject jsonObject = new JsonObject();
            List<String> list = new ArrayList<>();
            jsonObject.addProperty("ShortCircuit", false);
            if (shortCircuitArgument != null) {
                shortCircuitArgument.onShortCircuitArgReceived(jsonObject, list);
            }
        });

        binding.loadFlowChip.setOnClickListener(v -> {
            if (requireActivity() instanceof MapActivity) {
                MapActivity activity = (MapActivity) requireActivity();
                dismiss();
                activity.openLoadFlow();
            }
        });

    }
}
