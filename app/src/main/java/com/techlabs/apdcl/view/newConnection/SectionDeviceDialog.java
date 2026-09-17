package com.techlabs.apdcl.view.newConnection;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.DataBase.Room.AppDatabase;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.DefaultCustomer;
import com.techlabs.apdcl.Utils.ListDataManager;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.callback.AddDevice;
import com.techlabs.apdcl.Utils.custom.UTM;
import com.techlabs.apdcl.adapters.DynamicFragmentAdapter;
import com.techlabs.apdcl.databinding.SectionDialogLayoutBinding;
import com.techlabs.apdcl.models.PhaseStatus;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.sxst.device.BreakerDialogFragment;
import com.techlabs.apdcl.view.sxst.device.CapacitorDialogFragment;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SectionDeviceDialog extends Dialog {

    private SectionDialogLayoutBinding binding;
    private final Context mainContext;
    private List<GeoPoint> newSectionGeoPointList = new ArrayList<>();
    private final String networkId;
    private AddDevice addDevice;
    private final String nodeId;
    private PrefManager prefManager;
    private DynamicFragmentAdapter adapter;
    private String phase;
    private int tabPosition;
    private final JsonObject sectionData = new JsonObject();
    private final JsonObject sectionObject1 = new JsonObject();
    private final JsonObject transformerObject = new JsonObject();
    private final JsonObject fuseObject = new JsonObject();
    private final JsonObject switchObject = new JsonObject();
    private final JsonObject breakerObject = new JsonObject();
    private final JsonObject capacitorObject = new JsonObject();
    private final JsonObject spotLoadObject = new JsonObject();
    private String sectionID;
    private final String applicationId;
    private final JsonArray devicesArrays = new JsonArray();
    private final String nodeIdX;
    private final String nodeIdY;
    private final String equipVoltage;
    private boolean isThreePhase;
    private boolean isByPhase;

    public SectionDeviceDialog(@NonNull Context context, List<GeoPoint> newSectionGeoPointList, String networkId, String nodeId, String applicationId, String nodeIdX, String nodeIdY, String equipVoltage) {
        super(context);
        this.mainContext = context;
        this.newSectionGeoPointList = newSectionGeoPointList;
        this.networkId = networkId;
        this.nodeId = nodeId;
        this.applicationId = applicationId;
        this.nodeIdX = nodeIdX;
        this.nodeIdY = nodeIdY;
        this.equipVoltage = equipVoltage;
    }

    private String getToNodeId() {
        if (newSectionGeoPointList != null && !newSectionGeoPointList.isEmpty()) {
            GeoPoint lastPoint = newSectionGeoPointList.get(newSectionGeoPointList.size() - 1);
            UTM utmPoint = UTM.latLonToUTM(lastPoint.getLatitude(), lastPoint.getLongitude());
            return utmPoint.easting + "_" + utmPoint.northing;
        }
        return "";
    }
    @SuppressLint({"UseCompatLoadingForDrawables", "NotifyDataSetChanged", "SetTextI18n"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = SectionDialogLayoutBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());
        Objects.requireNonNull(getWindow()).setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        View MainLayoutBackGround = getWindow().getDecorView().getRootView();
        MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_background));

        addDevice = (AddDevice) mainContext;
        prefManager = new PrefManager(mainContext);
        Args.getNSCSelectedType().observe((LifecycleOwner) mainContext, new Observer<String>() {
            @Override
            public void onChanged(String selectedType) {
                if (binding != null) {
                    switch (selectedType) {
                        case "Cable":
                            binding.sectionIdEdt.setText("CA_");
                            break;
                        case "Overhead":
                            binding.sectionIdEdt.setText("OH_");
                            break;
                        case "UnbalanceOverhead":
                            binding.sectionIdEdt.setText("UO_");
                            break;
                        default:
                            binding.sectionIdEdt.setText("SEC_");
                            break;
                    }
                }
            }
        });

        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.idWorkTask.setVisibility(View.VISIBLE);
            binding.idWorkTask.setText(prefManager.getApplicationID());
        } else {
            binding.idWorkTask.setVisibility(View.GONE);
        }
        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getPhaseStatus("ConnectedPhase", prefManager.getUserType(), nodeIdX, nodeIdY, prefManager.getDBName());
        } else {
            Snackbar.make(binding.getRoot(), mainContext.getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAction("Retry", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                        getPhaseStatus("ConnectedPhase", prefManager.getUserType(), nodeIdX, nodeIdY, prefManager.getDBName());
                    }
                }
            }).show();
        }

        binding.okbtn.setOnClickListener(v -> {
            for (int i = 0; i < adapter.getItemCount(); i++) {
                if (Objects.equals(adapter.getPageTitle(i), "Section")) {
                    Args.setNSCSectionValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Transformer")) {
                    Args.setNSCIsTransformerValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Fuse")) {
                    Args.setNSCIsFuseValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Switch")) {
                    Args.setNSCIsSwitchValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Breaker")) {
                    Args.setISBreakerValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Capacitor")) {
                    Args.setIsCapacitorValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad By Phase")) {
                    Args.setNSCIsSpotloadValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad Three Phase")) {
                    Args.setNSCIsSpotloadValidate(true);
                }
            }
            if (binding != null) {
                checkDetails();
            }
        });

        binding.canclebtn.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    AppDatabase database = AppDatabase.getInstance(mainContext);
                    database.customerDataDao().deleteAll();
                    ListDataManager.clearData();
                    ListDataManager.clearDefaultData();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (addDevice != null) {
                            JsonObject jsonObject = new JsonObject();
                            jsonObject.addProperty("isCancel", true);
                            addDevice.addDevice("98", jsonObject);
                        }
                        dismiss();
                    });
                } catch (Exception e) {
                    Log.e("SpotLoadDatabase", "Error deleting all CustomerData entries: " + e.getMessage(), e);
                }
            }).start();
        });

        binding.viewPager.setVisibility(View.VISIBLE);
        binding.tablayout.setVisibility(View.VISIBLE);

        ViewPager2 viewPager = binding.viewPager;
        TabLayout tabLayout = binding.tablayout;

        SectionFragment sectionNSCFragment = new SectionFragment();
        Bundle bundle = new Bundle();
        bundle.putString("Network", networkId);
        bundle.putString("applicationId", applicationId);
        bundle.putString("Voltage", equipVoltage);
        sectionNSCFragment.setArguments(bundle);
        adapter = new DynamicFragmentAdapter((FragmentActivity) mainContext);
        adapter.addFragment(sectionNSCFragment, "Section");
        viewPager.requestLayout();
        adapter.notifyDataSetChanged();

        binding.viewPager.setAdapter(adapter);
        Args.setNSCSectionValidate(true);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> tab.setText(adapter.getPageTitle(position))).attach();

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(adapter.getPageTitle(position));
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    tabPosition = tab.getPosition();
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {

                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {

                }
            });
        }).attach();

        binding.addDevice.setOnClickListener(v -> {
            if (binding.phaseA.isChecked() && binding.phaseB.isChecked() && binding.phaseC.isChecked()) {
                phase = "7";
            } else if (binding.phaseB.isChecked() && binding.phaseC.isChecked()) {
                phase = "6";
            } else if (binding.phaseA.isChecked() && binding.phaseC.isChecked()) {
                phase = "5";
            } else if (binding.phaseA.isChecked() && binding.phaseB.isChecked()) {
                phase = "4";
            } else if (binding.phaseC.isChecked()) {
                phase = "3";
            } else if (binding.phaseB.isChecked()) {
                phase = "2";
            } else {
                phase = "1";
            }

            PopupMenu popupMenu = new PopupMenu(mainContext, v);
            popupMenu.getMenuInflater().inflate(R.menu.add_device_menu, popupMenu.getMenu());
            popupMenu.setForceShowIcon(true);

            boolean isAugmentationFlow = prefManager.getIsAugmentationSXST();
            boolean beforeLoad = Args.getLoadFlowBeforeValidate().getValue() != null && Args.getLoadFlowBeforeValidate().getValue();
            MenuItem dt = popupMenu.getMenu().findItem(R.id.transformer_menu);
            if (dt != null) {
                dt.setVisible(isAugmentationFlow || !beforeLoad);
            }
            MenuItem sw = popupMenu.getMenu().findItem(R.id.switching_protective_device_menu);
            if (sw != null) {
                sw.setVisible(isAugmentationFlow || !beforeLoad);
            }
            MenuItem breakerMenuItem = popupMenu.getMenu().findItem(R.id.breaker_menu);
            if (breakerMenuItem != null) {
                breakerMenuItem.setVisible(isAugmentationFlow || !beforeLoad);
            }
            MenuItem shuntCapacitorMenuItem = popupMenu.getMenu().findItem(R.id.shunt_capacitor_menu);
            if (shuntCapacitorMenuItem != null) {
                shuntCapacitorMenuItem.setVisible(isAugmentationFlow || !beforeLoad);
            }
            MenuItem load = popupMenu.getMenu().findItem(R.id.spotLoad_menu);
            if (load != null) {
                load.setVisible(isAugmentationFlow || beforeLoad);
            }

            if (!adapter.getTitleList().contains("Section") && adapter.getItemCount() == 1) {
                popupMenu.getMenu().getItem(0).setEnabled(false);
                popupMenu.getMenu().getItem(1).setEnabled(false);
            } else {
                popupMenu.getMenu().getItem(0).setEnabled(true);
                popupMenu.getMenu().getItem(1).setEnabled(true);
            }

            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @SuppressLint("NonConstantResourceId")
                @Override
                public boolean onMenuItemClick(MenuItem menuItem) {
                    switch (menuItem.getItemId()) {
                        case R.id.transformer_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "Transformer")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    TransformerFragment transformerNSCFragment = new TransformerFragment(networkId, applicationId, equipVoltage != null ? equipVoltage : "");
                                    adapter.addFragment(transformerNSCFragment, "Transformer");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsTransformerValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 2) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    TransformerFragment transformerNSCFragment = new TransformerFragment(networkId, applicationId, equipVoltage != null ? equipVoltage : "");
                                    adapter.addFragment(transformerNSCFragment, "Transformer");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsTransformerValidate(true);
                                }
                            }
                            return true;

                        case R.id.fuse_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "Fuse")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    FuseFragment fuseNSCFragment = new FuseFragment(networkId, applicationId, equipVoltage != null ? equipVoltage : "");
                                    adapter.addFragment(fuseNSCFragment, "Fuse");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsFuseValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 2) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    FuseFragment fuseNSCFragment = new FuseFragment(networkId, applicationId, equipVoltage != null ? equipVoltage : "");
                                    adapter.addFragment(fuseNSCFragment, "Fuse");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsFuseValidate(true);
                                }
                            }
                            return true;

                        case R.id.switched_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "Switch")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    SwitchFragment switchNSCFragment = new SwitchFragment(networkId, applicationId, equipVoltage != null ? equipVoltage : "");
                                    adapter.addFragment(switchNSCFragment, "Switch");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsSwitchValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 2) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    SwitchFragment switchNSCFragment = new SwitchFragment(networkId, applicationId, equipVoltage != null ? equipVoltage : "");
                                    adapter.addFragment(switchNSCFragment, "Switch");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsSwitchValidate(true);
                                }
                            }
                            return true;

                        case R.id.breaker_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "Breaker")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new BreakerDialogFragment(networkId, 0, equipVoltage != null ? equipVoltage : ""), "Breaker");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setISBreakerValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 2) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new BreakerDialogFragment(networkId, -1, equipVoltage != null ? equipVoltage : ""), "Breaker");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setISBreakerValidate(true);
                                }
                            }
                            return true;

                        case R.id.shunt_capacitor_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "Capacitor")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new CapacitorDialogFragment(networkId, 0, equipVoltage != null ? equipVoltage : ""), "Capacitor");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsCapacitorValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 2) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new CapacitorDialogFragment(networkId, -1, equipVoltage != null ? equipVoltage : ""), "Capacitor");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsCapacitorValidate(true);
                                }
                            }
                            return true;

                        case R.id.byPhase:
                            if (Args.getLoadFlowBeforeValidate().getValue() == null || !Args.getLoadFlowBeforeValidate().getValue()) {
                                Snackbar.make(binding.getRoot(), "First run Before LoadFlow", Snackbar.LENGTH_SHORT).show();
                                return true;
                            }
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "SpotLoad By Phase")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new SpotloadFragment("byPhase", phase, applicationId, mainContext), "SpotLoad By Phase");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsSpotloadValidate(true);
                                    Args.setPhaseValidate(phase);

                                    if (!adapter.getTitleList().contains("SpotLoad Three Phase")) {
                                        binding.phaseA.setEnabled(true);
                                        binding.phaseA.setFocusable(true);
                                        binding.phaseA.setClickable(true);

                                        binding.phaseB.setEnabled(true);
                                        binding.phaseB.setFocusable(true);
                                        binding.phaseB.setClickable(true);

                                        binding.phaseC.setEnabled(true);
                                        binding.phaseC.setFocusable(true);
                                        binding.phaseC.setClickable(true);
                                    }

                                }
                            } else {
                                if (adapter.getItemCount() < 2) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new SpotloadFragment("byPhase", phase, applicationId, mainContext), "SpotLoad By Phase");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setNSCIsSpotloadValidate(true);
                                    Args.setPhaseValidate(phase);

                                    if (!adapter.getTitleList().contains("SpotLoad Three Phase")) {
                                        binding.phaseA.setEnabled(true);
                                        binding.phaseA.setFocusable(true);
                                        binding.phaseA.setClickable(true);

                                        binding.phaseB.setEnabled(true);
                                        binding.phaseB.setFocusable(true);
                                        binding.phaseB.setClickable(true);

                                        binding.phaseC.setEnabled(true);
                                        binding.phaseC.setFocusable(true);
                                        binding.phaseC.setClickable(true);
                                    }
                                }
                            }

                            return true;

                        case R.id.threePhase:
                            if (Args.getLoadFlowBeforeValidate().getValue() == null || !Args.getLoadFlowBeforeValidate().getValue()) {
                                Snackbar.make(binding.getRoot(), "First run Before LoadFlow", Snackbar.LENGTH_SHORT).show();
                                return true;
                            }
                            if (adapter.getTitleList().contains("Section")) {
                                if (!isByPhase) {
                                    if (adapter.getItemCount() < 2 && !Objects.equals(adapter.getPageTitle(tabPosition), "SpotLoad")) {
                                        menuItem.setChecked(!menuItem.isChecked());
                                        adapter.addFragment(new SpotloadFragment("ThreePhase", phase, applicationId, mainContext), "SpotLoad Three Phase");
                                        binding.viewPager.setAdapter(adapter);
                                        viewPager.requestLayout();
                                        adapter.notifyDataSetChanged();
                                        Args.setNSCIsSpotloadValidate(true);
                                        Args.setPhaseValidate(phase);

                                        binding.phaseA.setChecked(true);
                                        binding.phaseA.setEnabled(false);
                                        binding.phaseA.setFocusable(false);
                                        binding.phaseA.setClickable(false);

                                        binding.phaseB.setChecked(true);
                                        binding.phaseB.setEnabled(false);
                                        binding.phaseB.setFocusable(false);
                                        binding.phaseB.setClickable(false);

                                        binding.phaseC.setChecked(true);
                                        binding.phaseC.setEnabled(false);
                                        binding.phaseC.setFocusable(false);
                                        binding.phaseC.setClickable(false);

                                    }
                                } else {
                                    Snackbar.make(binding.getRoot(), "Devices Install By Phase", Snackbar.LENGTH_SHORT).show();
                                }
                            } else {
                                if (!isByPhase) {
                                    if (adapter.getItemCount() < 2) {
                                        menuItem.setChecked(!menuItem.isChecked());
                                        adapter.addFragment(new SpotloadFragment("ThreePhase", phase, applicationId, mainContext), "SpotLoad Three Phase");
                                        binding.viewPager.setAdapter(adapter);
                                        viewPager.requestLayout();
                                        adapter.notifyDataSetChanged();
                                        Args.setNSCIsSpotloadValidate(true);
                                        Args.setPhaseValidate(phase);

                                        binding.phaseA.setChecked(true);
                                        binding.phaseA.setEnabled(false);
                                        binding.phaseA.setFocusable(false);
                                        binding.phaseA.setClickable(false);

                                        binding.phaseB.setChecked(true);
                                        binding.phaseB.setEnabled(false);
                                        binding.phaseB.setFocusable(false);
                                        binding.phaseB.setClickable(false);

                                        binding.phaseC.setChecked(true);
                                        binding.phaseC.setEnabled(false);
                                        binding.phaseC.setFocusable(false);
                                        binding.phaseC.setClickable(false);
                                    }
                                } else {
                                    Snackbar.make(binding.getRoot(), "Devices Install By Phase", Snackbar.LENGTH_SHORT).show();
                                }
                            }

                            return true;

                        default:
                            return false;
                    }
                }
            });
            popupMenu.show();
        });

        binding.removeDevice.setOnClickListener(v -> {
            if (adapter.getItemCount() == 0) {
                binding.removeDevice.setEnabled(false);
                Snackbar.make(binding.getRoot(), "No Devices Added !", Snackbar.LENGTH_SHORT).show();
                return;
            } else {
                binding.removeDevice.setEnabled(true);
            }

            int position = tabPosition;
            boolean moreThanOneTab = adapter.getItemCount() > 1;
            boolean hasSectionTab = adapter.hasFragmentWithTitle("Section");
            boolean currentIsSection =
                    "Section".contentEquals(Objects.requireNonNull(adapter.getPageTitle(position)));

            if (hasSectionTab && moreThanOneTab && currentIsSection) {
                for (int i = 0; i < adapter.getItemCount(); i++) {
                    if (!"Section".contentEquals(Objects.requireNonNull(adapter.getPageTitle(i)))) {
                        position = i;
                        break;
                    }
                }
            }

            CharSequence csTitle = adapter.getPageTitle(position);
            String title = csTitle != null ? csTitle.toString() : "";

            adapter.removeFragment(position);

            if (adapter.getItemCount() == 0) {
                binding.viewPager.setAdapter(null);
            } else {
                binding.viewPager.setCurrentItem(0, false);
            }
            resetValidationFlagsForTitle(title);
            if ("Section".equals(title)) {
                binding.sectionIdEdt.setText("SEC_");
            }

        });
    }

    private void resetValidationFlagsForTitle(String title) {
        switch (title) {
            case "Transformer":
                Args.setIsTransformerValidate(false);
                break;

            case "Fuse":
                Args.setIsFuseValidate(false);
                break;

            case "Switch":
                Args.setIsSwitchValidate(false);
                break;

            case "Breaker":
                Args.setISBreakerValidate(false);
                break;

            case "Capacitor":
                Args.setIsCapacitorValidate(false);
                break;

            case "SpotLoad By Phase":
                Args.setIsSpotloadValidate(false);
                binding.phaseA.setEnabled(true);
                binding.phaseA.setFocusable(true);
                binding.phaseA.setClickable(true);

                binding.phaseB.setEnabled(true);
                binding.phaseB.setFocusable(true);
                binding.phaseB.setClickable(true);

                binding.phaseC.setEnabled(true);
                binding.phaseC.setFocusable(true);
                binding.phaseC.setClickable(true);
                break;

            case "SpotLoad Three Phase":
                Args.setIsSpotloadValidate(false);
                binding.phaseA.setEnabled(true);
                binding.phaseA.setFocusable(true);
                binding.phaseA.setClickable(true);

                binding.phaseB.setEnabled(true);
                binding.phaseB.setFocusable(true);
                binding.phaseB.setClickable(true);

                binding.phaseC.setEnabled(true);
                binding.phaseC.setFocusable(true);
                binding.phaseC.setClickable(true);
                break;

            case "Section":
                Args.setSectionValidate(false);
                break;
        }
    }

    private void getPhaseStatus(String connectedPhase, String userType, String nodeIdX, String nodeIdY, String dbName) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("Type", connectedPhase);
        jsonObject.addProperty("UserType", userType);
        jsonObject.addProperty("NodeX", nodeIdX);
        jsonObject.addProperty("NodeY", nodeIdY);
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("id", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("CYMDBNET", dbName);
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<PhaseStatus> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.checkSXSTPhase(jsonObject);
        }else {
            call = apiInterface.getPhaseStatus(jsonObject);
        }
        call.enqueue(new Callback<PhaseStatus>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<PhaseStatus> call, @NonNull Response<PhaseStatus> response) {
                if (response.code() == 200) {
                    PhaseStatus phaseStatus = response.body();
                    assert phaseStatus != null;
                    if (phaseStatus.getPhase() != null) {
                        switch (phaseStatus.getPhase()) {
                            case "1":
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(false);
                                binding.phaseC.setChecked(false);
                                isByPhase = true;
                                break;
                            case "2":
                                binding.phaseA.setChecked(false);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(false);
                                isByPhase = true;
                                break;
                            case "3":
                                binding.phaseA.setChecked(false);
                                binding.phaseB.setChecked(false);
                                binding.phaseC.setChecked(true);
                                isByPhase = true;
                                break;
                            case "4":
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(false);
                                isByPhase = true;
                                break;
                            case "5":
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(false);
                                binding.phaseC.setChecked(true);
                                isByPhase = true;
                                break;
                            case "6":
                                binding.phaseA.setChecked(false);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(true);
                                isByPhase = true;
                                break;
                            default:
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(true);
                                isThreePhase = true;
                                break;
                        }
                    }
                } else {
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(mainContext.getString(R.string.error_msg));
                    Ok.setOnClickListener(v -> getPhaseStatus(connectedPhase, userType, nodeIdX, nodeIdY, dbName));
                    Toast toast = new Toast(mainContext);
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PhaseStatus> call, @NonNull Throwable t) {
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView description = layout.findViewById(R.id.descripTv);
                header.setText(mainContext.getString(R.string.error));
                description.setText(mainContext.getString(R.string.error_msg));
                Ok.setOnClickListener(v -> getPhaseStatus(connectedPhase, userType, nodeIdX, nodeIdY, dbName));
                Toast toast = new Toast(mainContext);
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
            }
        });
    }

    @Override
    public void dismiss() {
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(mainContext);
                database.customerDataDao().deleteAll();
                ListDataManager.clearData();
                ListDataManager.clearDefaultData();
            } catch (Exception e) {
                Log.e("SpotLoadDatabase", "Error deleting all CustomerData entries: " + e.getMessage(), e);
            }
        }).start();
        super.dismiss();
        binding = null;
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (addDevice != null) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("isCancel", true);
            addDevice.addDevice("98", jsonObject);
            dismiss();
        }
        dismiss();
    }

    private void checkDetails() {
        binding.sectionIdEdt.setError(null);
        binding.zoneTv.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (TextUtils.isEmpty(binding.zoneTv.getText().toString().trim())) {
            binding.zoneTv.setError(Html.fromHtml("<font color='red'>Please enter zone!</font>"));
            focusView = binding.zoneTv;
            isCancel = true;
        }

        if (TextUtils.isEmpty(binding.sectionIdEdt.getText().toString().trim())) {
            binding.sectionIdEdt.setError(Html.fromHtml("<font color='red'>Please enter number</font>"));
            focusView = binding.sectionIdEdt;
            isCancel = true;
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            getPhase();
        }
    }

    private void getPhase() {
        try {
            if (binding.phaseA.isChecked() && binding.phaseB.isChecked() && binding.phaseC.isChecked()) {
                phase = "7";
            } else if (binding.phaseB.isChecked() && binding.phaseC.isChecked()) {
                phase = "6";
            } else if (binding.phaseA.isChecked() && binding.phaseC.isChecked()) {
                phase = "5";
            } else if (binding.phaseA.isChecked() && binding.phaseB.isChecked()) {
                phase = "4";
            } else if (binding.phaseC.isChecked()) {
                phase = "3";
            } else if (binding.phaseB.isChecked()) {
                phase = "2";
            } else {
                phase = "1";
            }

            sectionID = binding.sectionIdEdt.getText().toString();

            for (int i = 0; i < adapter.getItemCount(); i++) {
                if (Objects.equals(adapter.getPageTitle(i), "Section")) {
                    getSectionData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Transformer")) {
                    getTransformerData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Fuse")) {
                    getFuseData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Switch")) {
                    getSwitchData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Breaker")) {
                    getBreakerData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Capacitor")) {
                    getCapacitorData();

                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad By Phase")) {
                    getSpotLoadData();

                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad Three Phase")) {
                    getSpotLoadData();
                }
            }

        } catch (Exception e) {
            Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
        }
    }

    private void getSectionData() {
        Args.getNSCSectionParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && nodeId != null && bundle.getString("CableID") != null && sectionObject1.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        sectionObject1.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        sectionObject1.addProperty("DeviceType", bundle.getString("DeviceType"));
                        sectionObject1.addProperty("Location", "0");
                        sectionObject1.addProperty("Status", bundle.getString("Status"));
                        sectionObject1.addProperty("EquipmentID", bundle.getString("CableID"));
                        sectionData.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        sectionData.addProperty("DeviceType", bundle.getString("DeviceType"));

                        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            String deviceTypeCode = bundle.getString("DeviceType");
                            String deviceTypeLabel;
                            String equipmentKey;
                            if ("1".equals(deviceTypeCode)) {
                                deviceTypeLabel = "Cable";
                                equipmentKey = "CableID";
                            } else if ("23".equals(deviceTypeCode)) {
                                deviceTypeLabel = "UnbalanceOverhead";
                                equipmentKey = "LineID";
                            } else {
                                deviceTypeLabel = "OverheadLine";
                                equipmentKey = "LineID";
                            }
                            sectionObject1.addProperty("DeviceType", deviceTypeLabel);
                            sectionObject1.addProperty(equipmentKey, bundle.getString("CableID"));
                            sectionObject1.addProperty("Length", ResponseDataUtils.calculateTotalDistance(newSectionGeoPointList));
                            sectionObject1.addProperty("ConnectionStatus", "0".equals(bundle.getString("Status")) ? "Connected" : "Disconnected");
                            sectionObject1.addProperty("Phase", phase);
                            sectionObject1.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                            sectionObject1.addProperty("old_task", "");
                            sectionObject1.add("Structure", new JsonArray());
                        }

                        devicesArrays.add(sectionObject1);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }
        });
    }

    private void getTransformerData() {
        Args.getNSCTransformerParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentID") != null && transformerObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        transformerObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        transformerObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        if (sectionObject1.isEmpty()) {
                            transformerObject.addProperty("Location", "0");
                        } else {
                            transformerObject.addProperty("Location", bundle.getString("Location"));
                        }
                        transformerObject.addProperty("Status", bundle.getString("Status"));
                        transformerObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            transformerObject.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                            transformerObject.addProperty("old_task", "");
                            transformerObject.add("Structure", new JsonArray());
                        }
                        devicesArrays.add(transformerObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }

        });
    }

    private void getFuseData() {
        Args.getNSCFuseParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentID") != null && fuseObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        fuseObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        fuseObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        if (sectionObject1.isEmpty()) {
                            fuseObject.addProperty("Location", "0");
                        } else {
                            fuseObject.addProperty("Location", bundle.getString("Location"));
                        }
                        fuseObject.addProperty("Status", bundle.getString("Status"));
                        fuseObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            fuseObject.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                            fuseObject.addProperty("old_task", "");
                            fuseObject.add("Structure", new JsonArray());
                        }
                        devicesArrays.add(fuseObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }

        });
    }

    private void getSwitchData() {
        Args.getNSCSwitchParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentID") != null && switchObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        switchObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        switchObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        if (sectionObject1.isEmpty()) {
                            switchObject.addProperty("Location", "0");
                        } else {
                            switchObject.addProperty("Location", bundle.getString("Location"));
                        }
                        switchObject.addProperty("Status", bundle.getString("Status"));
                        switchObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            switchObject.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                            switchObject.addProperty("old_task", "");
                            switchObject.add("Structure", new JsonArray());
                        }
                        devicesArrays.add(switchObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }

        });
    }

    private void getBreakerData() {
        Args.getBreakerParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentId") != null && breakerObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        breakerObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        breakerObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        if (sectionObject1.isEmpty()) {
                            breakerObject.addProperty("Location", "0");
                        } else {
                            breakerObject.addProperty("Location", bundle.getString("Location"));
                        }
                        breakerObject.addProperty("ConnectionStatus", bundle.getString("ConnectionStatus"));
                        breakerObject.addProperty("Status", bundle.getString("Status"));
                        breakerObject.addProperty("NormalStatus", bundle.getString("NormalStatus"));
                        breakerObject.addProperty("ClosedPhase", bundle.getString("ClosedPhase"));
                        breakerObject.addProperty("EquipmentId", bundle.getString("EquipmentId"));
                        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            breakerObject.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                            breakerObject.addProperty("old_task", "");
                            breakerObject.add("Structure", new JsonArray());
                        }
                        devicesArrays.add(breakerObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }

        });
    }

    private void getCapacitorData() {
        Args.getCapacitorParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentId") != null && capacitorObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        capacitorObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        capacitorObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        if (sectionObject1.isEmpty()) {
                            capacitorObject.addProperty("Location", "0");
                        } else {
                            capacitorObject.addProperty("Location", bundle.getString("Location"));
                        }
                        capacitorObject.addProperty("ConnectionStatus", bundle.getString("ConnectionStatus"));
                        capacitorObject.addProperty("Status", bundle.getString("Status"));
                        capacitorObject.addProperty("EquipmentId", bundle.getString("EquipmentId"));
                        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            capacitorObject.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                            capacitorObject.addProperty("old_task", "");
                            capacitorObject.add("Structure", new JsonArray());
                        }
                        devicesArrays.add(capacitorObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }

        });
    }

    private void getSpotLoadData() {
        Args.getNSCSpotloadParameter().observe((LifecycleOwner) mainContext, new Observer<Bundle>() {
            @Override
            public void onChanged(Bundle bundle) {
                if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("PhaseType") != null && bundle.getString("Status") != null && spotLoadObject.isEmpty()) {
                    try {
                        if (!sectionData.isEmpty()) {
                            spotLoadObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                            spotLoadObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                            spotLoadObject.addProperty("Location", bundle.getString("Location"));
                            spotLoadObject.addProperty("PhaseType", bundle.getString("PhaseType"));
                            spotLoadObject.addProperty("LoadValueType", bundle.getString("LoadValueType", "2"));
                            JsonArray jsonArray1 = new JsonArray();
                            if (!ListDataManager.getData().isEmpty()) {
                                for (int i = 0; i < ListDataManager.getData().size(); i++) {
                                    jsonArray1.add(ListDataManager.getData().get(i));
                                }
                            } else {
                                DefaultCustomer defaultCustomer = new DefaultCustomer(phase, bundle.getString("PhaseType"));
                                defaultCustomer.OneCustomer();

                                jsonArray1.add(ListDataManager.getDefaultData().get(0));

                            }
                            spotLoadObject.add("CustomerData", jsonArray1);
                            if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                                spotLoadObject.addProperty("task_name", Args.getNSCSelectedTaskName().getValue());
                                spotLoadObject.addProperty("old_task", "");
                                spotLoadObject.add("Structure", new JsonArray());
                            }
                            devicesArrays.add(spotLoadObject);
                            sendData();
                            ListDataManager.clearData();
                            ListDataManager.clearDefaultData();

                        } else {
                            getSectionDeviceData();
                        }
                    } catch (Exception e) {
                        Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                    }
                } else {
                    if (binding != null) {
                        Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                    }
                }
            }
        });
    }

    private void getSectionDeviceData() {
        if (phase != null && networkId != null && nodeId != null && prefManager.getApplicationID() != null) {
            sectionData.addProperty("Username", prefManager.getUserName());
            sectionData.addProperty("SectionId", sectionID);
            sectionData.addProperty("Phase", phase);
            sectionData.addProperty("NetworkId", networkId);
            sectionData.addProperty("FromNodeID", nodeId);
            sectionData.addProperty("ApplicationID", prefManager.getApplicationID());
            sectionData.addProperty("CYMDBNET", prefManager.getDBName());

            JsonArray latArray = new JsonArray();
            JsonArray lonArray = new JsonArray();

            if (newSectionGeoPointList != null) {
                for (GeoPoint point : newSectionGeoPointList) {
                    UTM utmPoint = UTM.latLonToUTM(point.getLatitude(), point.getLongitude());
                    latArray.add(utmPoint.easting);
                    lonArray.add(utmPoint.northing);
                }
            }

            sectionData.add("X", latArray);
            sectionData.add("Y", lonArray);

            for (int i = 0; i < adapter.getItemCount(); i++) {
                String title = (String) adapter.getPageTitle(i);

                if (title == null) continue;

                switch (title) {
                    case "Section":
                        getSectionData();
                        break;
                    case "Transformer":
                        getTransformerData();
                        break;

                    case "Fuse":
                        getFuseData();
                        break;

                    case "Switch":
                        getSwitchData();
                        break;

                    case "Breaker":
                        getBreakerData();
                        break;

                    case "Capacitor":
                        getCapacitorData();
                        break;

                    case "SpotLoad By Phase":
                        getSpotLoadData();
                        break;

                    case "SpotLoad Three Phase":
                        getSpotLoadData();
                        break;

                    default:
                        Log.w("TabHandler", "Unhandled tab title: " + title);
                        break;
                }
            }
        } else {
            Snackbar.make(binding.getRoot(), "Some Required Field is Empty!", Snackbar.LENGTH_LONG).show();
        }
    }

    private void sendData() {
        if (adapter.getItemCount() == devicesArrays.size()) {
            JsonObject jsonObject = new JsonObject();
            if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                JsonObject nscSxstSection = new JsonObject();
                nscSxstSection.addProperty("Username", prefManager.getUserName());
                nscSxstSection.addProperty("NetworkId", networkId);
                nscSxstSection.addProperty("SectionId", sectionID);
                nscSxstSection.addProperty("FromNodeID", nodeId);
                nscSxstSection.addProperty("ToNodeID", getToNodeId());
                nscSxstSection.addProperty("Phase", phase);
                if (sectionData.has("X")) {
                    nscSxstSection.add("X", sectionData.getAsJsonArray("X"));
                }
                if (sectionData.has("Y")) {
                    nscSxstSection.add("Y", sectionData.getAsJsonArray("Y"));
                }

                JsonObject jsonObject1 = new JsonObject();
                jsonObject1.add("Section", nscSxstSection);
                jsonObject1.add("Device", devicesArrays);
                JsonArray jsonArray = new JsonArray();
                jsonArray.add(jsonObject1);

                jsonObject.addProperty("application_id", prefManager.getApplicationID());
                jsonObject.addProperty("filename", prefManager.getFileName());
                jsonObject.addProperty("user_id", prefManager.getUserType());
                jsonObject.addProperty("finalize_status", "Pending");
                jsonObject.add("Data", jsonArray);
            } else {
                JsonObject jsonObject1 = new JsonObject();
                jsonObject1.add("Section", sectionData);
                jsonObject1.add("Device", devicesArrays);
                JsonArray jsonArray = new JsonArray();
                jsonArray.add(jsonObject1);
                jsonObject.add("Data", jsonArray);
            }
            if (addDevice != null) {
                addDevice.addDevice("98", jsonObject);
                dismiss();
            }
        } else {
            if (binding != null) {
                Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
            }
            getPhase();
        }
    }
}
