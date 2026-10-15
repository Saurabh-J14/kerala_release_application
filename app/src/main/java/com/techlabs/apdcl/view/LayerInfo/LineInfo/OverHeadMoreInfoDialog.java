package com.techlabs.apdcl.view.LayerInfo.LineInfo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;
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
import com.techlabs.apdcl.Utils.SectionCallBack;
import com.techlabs.apdcl.Utils.callback.AddDevice;
import com.techlabs.apdcl.adapters.DynamicFragmentAdapter;
import com.techlabs.apdcl.databinding.EditDeviceLayoutBinding;
import com.techlabs.apdcl.models.FindDeviceModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.LayerInfo.fragments.BreakerFragment;
import com.techlabs.apdcl.view.LayerInfo.fragments.CapacitorFragment;
import com.techlabs.apdcl.view.LayerInfo.fragments.FuseFragment;
import com.techlabs.apdcl.view.LayerInfo.fragments.OverheadFragment;
import com.techlabs.apdcl.view.LayerInfo.fragments.SpotLoadFragment;
import com.techlabs.apdcl.view.LayerInfo.fragments.SwitchFragment;
import com.techlabs.apdcl.view.LayerInfo.fragments.TransformerFragment;
import com.techlabs.apdcl.view.sxst.device.BreakerDialogFragment;
import com.techlabs.apdcl.view.sxst.device.CapacitorDialogFragment;
import com.techlabs.apdcl.view.sxst.device.FuseDialogFragment;
import com.techlabs.apdcl.view.sxst.device.SpotLoadDialogFragment;
import com.techlabs.apdcl.view.sxst.device.SwitchDialogFragment;
import com.techlabs.apdcl.view.sxst.device.TransformerDialogFragment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class OverHeadMoreInfoDialog extends Dialog implements SectionCallBack {

    private final Context mainContext;
    private EditDeviceLayoutBinding binding;
    private final String networkId;
    private final String voltage;
    private final String deviceNumber;
    private final String deviceType;
    private final String currentDeviceType;
    private PrefManager prefManager;
    private int tabPosition;
    private String phase;
    private DynamicFragmentAdapter adapter;
    private ViewPager2 viewPager;
    private AddDevice addDevice;

    private final LinkedHashMap<String, Integer> insertedDevices = new LinkedHashMap<>();
    private final LinkedHashMap<String, Integer> insertDevices = new LinkedHashMap<>();
    private final JsonArray deviceArray = new JsonArray();
    private final JsonObject sectionData = new JsonObject();

    private final JsonObject breakerObject = new JsonObject();
    private final JsonObject switchObject = new JsonObject();
    private final JsonObject fuseObject = new JsonObject();
    private final JsonObject transformerObject = new JsonObject();
    private final JsonObject capacitorObject = new JsonObject();
    private final JsonObject spotLoadObject = new JsonObject();

    private String location;
    private String length;
    private String fromNodeId = "";
    private String fromX = "0";
    private String fromY = "0";

    private boolean readOnly;

    public OverHeadMoreInfoDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType,boolean readOnly) {
        super(context);
        this.mainContext = context;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.currentDeviceType = deviceType;
        this.readOnly = readOnly;
        Args.transformerParameter.setValue(null);
        Args.breakerParameter.setValue(null);
        Args.switchParameter.setValue(null);
        Args.capacitorParameter.setValue(null);
        Args.fuseParameter.setValue(null);
        Args.spotloadParameter.setValue(null);
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "NotifyDataSetChanged"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addDevice = (AddDevice) mainContext;
        prefManager = new PrefManager(mainContext);
        Args.clearNSCTaskSelections();

        if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            binding = EditDeviceLayoutBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            Objects.requireNonNull(getWindow()).setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            View MainLayoutBackGround = getWindow().getDecorView().getRootView();
            MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_background));

            viewPager = binding.viewPager;
            TabLayout tabLayout = binding.tablayout;
            adapter = new DynamicFragmentAdapter((FragmentActivity) mainContext);

            binding.headerTitle.setText("Overhead Properties");

            binding.sectionIdEdt.setText(deviceNumber);
            binding.sectionIdEdt.setEnabled(false);

            // Add base tab
            OverheadFragment overheadFragment = new OverheadFragment(mainContext, this, networkId, voltage, deviceNumber, deviceType, readOnly);
            adapter.addFragment(overheadFragment, "Overhead");
            insertedDevices.put("Overhead", 2);
            viewPager.setAdapter(adapter);
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                getConnectedDevices();
            } else {
                Snackbar.make(binding.getRoot(), mainContext.getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAction("Retry", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                            getConnectedDevices();
                        }
                    }
                }).show();
            }

            binding.addDevice.setVisibility(View.VISIBLE);
            binding.removeDevice.setVisibility(View.INVISIBLE);
            binding.editBreakerLayout.setVisibility(View.VISIBLE);
            binding.imgClose.setVisibility(View.INVISIBLE);

            binding.imgClose.setOnClickListener(v -> {
                dismiss();
                adapter.clearFragments();
            });

            new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                tab.setText(adapter.getPageTitle(position));
            }).attach();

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

            binding.addDevice.setOnClickListener(v -> {
                try {
                    phase = getPhaseString();
                    PopupMenu popupMenu = new PopupMenu(mainContext, v);
                    popupMenu.getMenuInflater().inflate(R.menu.add_device_menu, popupMenu.getMenu());
                    popupMenu.setForceShowIcon(true);
                    popupMenu.setOnMenuItemClickListener(menuItem -> {
                        int itemId = menuItem.getItemId();
                        if (itemId == R.id.transformer_menu) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("Transformer")) {
                                TransformerDialogFragment transformerDialogFragment = new TransformerDialogFragment(networkId, 0, voltage);
                                transformerDialogFragment.setExistingLine(true);
                                adapter.addFragment(transformerDialogFragment, "Transformer");
                                insertDevices.put("Transformer", 5);
                                insertedDevices.put("Transformer", 5);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setIsTransformerValidate(true);
                            }
                            return true;
                        } else if (itemId == R.id.fuse_menu) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("Fuse")) {
                                FuseDialogFragment fuseDialogFragment = new FuseDialogFragment(networkId, 0, voltage);
                                fuseDialogFragment.setExistingLine(true);
                                adapter.addFragment(fuseDialogFragment, "Fuse");
                                insertDevices.put("Fuse", 14);
                                insertedDevices.put("Fuse", 14);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setIsFuseValidate(true);
                            }
                            return true;
                        } else if (itemId == R.id.breaker_menu) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("Breaker")) {
                                BreakerDialogFragment breakerDialogFragment = new BreakerDialogFragment(networkId, 0, voltage);
                                breakerDialogFragment.setExistingLine(true);
                                adapter.addFragment(breakerDialogFragment, "Breaker");
                                insertDevices.put("Breaker", 8);
                                insertedDevices.put("Breaker", 8);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setISBreakerValidate(true);
                            }
                            return true;
                        } else if (itemId == R.id.switched_menu) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("Switch")) {
                                SwitchDialogFragment switchDialogFragment = new SwitchDialogFragment(networkId, 0, voltage);
                                switchDialogFragment.setExistingLine(true);
                                adapter.addFragment(switchDialogFragment, "Switch");
                                insertDevices.put("Switch", 13);
                                insertedDevices.put("Switch", 13);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setIsSwitchValidate(true);
                            }
                            return true;
                        } else if (itemId == R.id.byPhase) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("SpotLoad By Phase")) {
                                if (adapter.hasFragmentWithTitle("SpotLoad Three Phase")) {
                                    Snackbar.make(binding.getRoot(), "SpotLoad Three Phase is already selected.", Snackbar.LENGTH_LONG).show();
                                    return true;
                                }
                                adapter.addFragment(new SpotLoadDialogFragment("byPhase", phase, 0), "SpotLoad By Phase");
                                insertDevices.put("SpotLoad By Phase", 20);
                                insertedDevices.put("SpotLoad By Phase", 20);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setIsSpotloadValidate(true);
                            }
                            return true;
                        } else if (itemId == R.id.threePhase) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("SpotLoad Three Phase")) {
                                if (adapter.hasFragmentWithTitle("SpotLoad By Phase")) {
                                    Snackbar.make(binding.getRoot(), "SpotLoad By Phase is already selected.", Snackbar.LENGTH_LONG).show();
                                    return true;
                                }
                                adapter.addFragment(new SpotLoadDialogFragment("ThreePhase", phase, 0), "SpotLoad Three Phase");
                                insertDevices.put("SpotLoad", 20);
                                insertedDevices.put("SpotLoad", 20);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setIsSpotloadValidate(true);
                            }
                            return true;
                        } else if (itemId == R.id.shunt_capacitor_menu) {
                            if (adapter.getItemCount() < 5 && !adapter.hasFragmentWithTitle("Capacitor")) {
                                CapacitorDialogFragment capacitorDialogFragment = new CapacitorDialogFragment(networkId, 0, voltage);
                                capacitorDialogFragment.setExistingLine(true);
                                adapter.addFragment(capacitorDialogFragment, "Capacitor");
                                insertDevices.put("Capacitor", 17);
                                insertedDevices.put("Capacitor", 17);
                                viewPager.setAdapter(adapter);
                                viewPager.requestLayout();
                                adapter.notifyDataSetChanged();
                                Args.setIsCapacitorValidate(true);
                            }
                            return true;
                        }
                        return false;
                    });
                    popupMenu.show();
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            });

            binding.removeDevice.setOnClickListener(v -> {
                if (adapter.getItemCount() <= 1) {
                    Snackbar.make(binding.getRoot(), "No added devices to remove!", Snackbar.LENGTH_SHORT).show();
                    return;
                }
                int position = tabPosition;
                if (position == 0) {
                    Snackbar.make(binding.getRoot(), "Cannot remove base Overhead tab!", Snackbar.LENGTH_SHORT).show();
                    return;
                }
                CharSequence csTitle = adapter.getPageTitle(position);
                String title = csTitle != null ? csTitle.toString() : "";
                adapter.removeFragment(position);
                insertedDevices.remove(title);
                insertDevices.remove(title);
                viewPager.setCurrentItem(0, false);
                switch (title) {
                    case "Transformer":
                        Args.setIsTransformerValidate(false);
                        break;
                    case "Fuse":
                        Args.setIsFuseValidate(false);
                        break;
                    case "Breaker":
                        Args.setISBreakerValidate(false);
                        break;
                    case "Switch":
                        Args.setIsSwitchValidate(false);
                        break;
                    case "Capacitor":
                        Args.setIsCapacitorValidate(false);
                        break;
                    case "SpotLoad By Phase":
                    case "SpotLoad Three Phase":
                        Args.setIsSpotloadValidate(false);
                        break;
                }

            });

            binding.canclebtn.setOnClickListener(v -> {
                adapter.clearFragments();
                dismiss();
            });

            binding.okbtn.setOnClickListener(v -> {
                if (!insertDevices.isEmpty()) {
                    for (int i = 0; i < adapter.getItemCount(); i++) {
                        String title = (String) adapter.getPageTitle(i);
                        if (title == null) continue;
                        if (title.equals("Transformer")) Args.setIsTransformerValidate(true);
                        else if (title.equals("Fuse")) Args.setIsFuseValidate(true);
                        else if (title.equals("Breaker")) Args.setISBreakerValidate(true);
                        else if (title.equals("Switch")) Args.setIsSwitchValidate(true);
                        else if (title.equals("SpotLoad By Phase") || title.equals("SpotLoad Three Phase"))
                            Args.setIsSpotloadValidate(true);
                        else if (title.equals("Capacitor")) Args.setIsCapacitorValidate(true);
                    }
                    CheckDetails();
                } else {
                    Fragment currentFragment = adapter.getFragmentAt(tabPosition);
                    if (currentFragment instanceof OverheadFragment) {
                        ((OverheadFragment) currentFragment).checkDetails();
                    } else if (currentFragment instanceof BreakerFragment) {
                        ((BreakerFragment) currentFragment).checkDetails();
                    } else if (currentFragment instanceof SwitchFragment) {
                        ((SwitchFragment) currentFragment).checkDetails();
                    } else if (currentFragment instanceof FuseFragment) {
                        ((FuseFragment) currentFragment).checkDetails();
                    } else if (currentFragment instanceof TransformerFragment) {
                        ((TransformerFragment) currentFragment).checkDetails();
                    }
                }
            });
        } else {
            Objects.requireNonNull(getWindow()).setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            View MainLayoutBackGround = getWindow().getDecorView().getRootView();
            MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_background));

            OverheadFragment overheadFragment = new OverheadFragment(mainContext, this, networkId, voltage, deviceNumber, deviceType, readOnly);
            View fragmentView = overheadFragment.onCreateView(getLayoutInflater(), null, null);
            setContentView(fragmentView);
            overheadFragment.onViewCreated(fragmentView, null);
        }
    }

    public String getPhaseString() {
        if (binding == null) {
            return "";
        }
        if (binding.phaseA.isChecked() && binding.phaseB.isChecked() && binding.phaseC.isChecked()) {
            return "7";
        } else if (binding.phaseB.isChecked() && binding.phaseC.isChecked()) {
            return "6";
        } else if (binding.phaseA.isChecked() && binding.phaseC.isChecked()) {
            return "5";
        } else if (binding.phaseA.isChecked() && binding.phaseB.isChecked()) {
            return "4";
        } else if (binding.phaseC.isChecked()) {
            return "3";
        } else if (binding.phaseB.isChecked()) {
            return "2";
        } else if (binding.phaseA.isChecked()) {
            return "1";
        }
        return "7";
    }

    private void CheckDetails() {
        try {
            if (!insertDevices.isEmpty()) {
                List<String> data = new ArrayList<>(insertDevices.keySet());
                for (int i = 0; i < data.size(); i++) {
                    int index = 0;
                    for (String key : insertedDevices.keySet()) {
                        if (key.equals(data.get(i))) {
                            if (adapter.getPageTitle(index).equals("Breaker")) {
                                Args.setISBreakerValidate(true);
                                getBreakerData();
                            } else if (adapter.getPageTitle(index).equals("Capacitor")) {
                                Args.setIsCapacitorValidate(true);
                                getCapacitorData();
                            } else if (adapter.getPageTitle(index).equals("Fuse")) {
                                Args.setIsFuseValidate(true);
                                getFuseData();
                            } else if (adapter.getPageTitle(index).equals("SpotLoad Three Phase") || adapter.getPageTitle(index).equals("SpotLoad By Phase")) {
                                Args.setIsSpotloadValidate(true);
                                getSpotLoadData();
                            } else if (adapter.getPageTitle(index).equals("Switch")) {
                                Args.setIsSwitchValidate(true);
                                getSwitchData();
                            } else if (adapter.getPageTitle(index).equals("Transformer")) {
                                Args.setIsTransformerValidate(true);
                                getTransformerData();
                            }
                            break;
                        }
                        index++;
                    }
                }
            }
        } catch (Exception e) {
            Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
        }
    }

    private void getBreakerData() {
        Args.getBreakerParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("ConnectionStatus") != null && bundle.getString("EquipmentId") != null && breakerObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        breakerObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        breakerObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            breakerObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            breakerObject.addProperty("Length", 0);
                        }
                        try {
                            breakerObject.addProperty("Location", Integer.parseInt(bundle.getString("Location", "1")));
                        } catch (Exception e) {
                            breakerObject.addProperty("Location", 1);
                        }
                        breakerObject.addProperty("ConnectionStatus", bundle.getString("ConnectionStatus"));
                        breakerObject.addProperty("EquipmentId", bundle.getString("EquipmentId"));
                        breakerObject.addProperty("Phase", !TextUtils.isEmpty(phase) ? phase : "7");
                        try {
                            breakerObject.addProperty("Status", Integer.parseInt(bundle.getString("Status", "0")));
                        } catch (Exception e) {
                            breakerObject.addProperty("Status", 0);
                        }
                        try {
                            breakerObject.addProperty("NormalStatus", Integer.parseInt(bundle.getString("NormalStatus", "1")));
                        } catch (Exception e) {
                            breakerObject.addProperty("NormalStatus", 1);
                        }
                        try {
                            breakerObject.addProperty("ClosedPhase", Integer.parseInt(bundle.getString("ClosedPhase", "7")));
                        } catch (Exception e) {
                            breakerObject.addProperty("ClosedPhase", 7);
                        }
                        breakerObject.addProperty("NumberOfCableInParallel", 1);
                        Args.addNSCTaskSelection(breakerObject, "Breaker");
                        deviceArray.add(breakerObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            }
        });
    }

    private void getSwitchData() {
        Args.getSwitchParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("ConnectionStatus") != null && bundle.getString("EquipmentId") != null && switchObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        switchObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        switchObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            switchObject.addProperty("Location", Integer.parseInt(bundle.getString("Location", "1")));
                        } catch (Exception e) {
                            switchObject.addProperty("Location", 1);
                        }
                        try {
                            switchObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            switchObject.addProperty("Length", 0);
                        }
                        switchObject.addProperty("ConnectionStatus", bundle.getString("ConnectionStatus"));
                        switchObject.addProperty("EquipmentId", bundle.getString("EquipmentId"));
                        try {
                            switchObject.addProperty("ClosedPhase", Integer.parseInt(bundle.getString("ClosedPhase", "7")));
                        } catch (Exception e) {
                            switchObject.addProperty("ClosedPhase", 7);
                        }
                        Args.addNSCTaskSelection(switchObject, "Switch");
                        deviceArray.add(switchObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            }
        });
    }

    private void getFuseData() {
        Args.getFuseParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentID") != null && fuseObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        fuseObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        fuseObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            fuseObject.addProperty("Location", Integer.parseInt(bundle.getString("Location", "1")));
                        } catch (Exception e) {
                            fuseObject.addProperty("Location", 1);
                        }
                        try {
                            fuseObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            fuseObject.addProperty("Length", 0);
                        }
                        fuseObject.addProperty("Status", bundle.getString("Status"));
                        fuseObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        try {
                            fuseObject.addProperty("ClosedPhase", Integer.parseInt(bundle.getString("ClosedPhase", "7")));
                        } catch (Exception e) {
                            fuseObject.addProperty("ClosedPhase", 7);
                        }
                        Args.addNSCTaskSelection(fuseObject, "Fuse");
                        deviceArray.add(fuseObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            }
        });
    }

    private void getTransformerData() {
        Args.getTransformerParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentID") != null && transformerObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        transformerObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        transformerObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            transformerObject.addProperty("Location", Integer.parseInt(bundle.getString("Location", "1")));
                        } catch (Exception e) {
                            transformerObject.addProperty("Location", 1);
                        }
                        try {
                            transformerObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            transformerObject.addProperty("Length", 0);
                        }
                        transformerObject.addProperty("Status", bundle.getString("Status"));
                        transformerObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        transformerObject.addProperty("DTCName", bundle.getString("dtName"));
                        Args.addNSCTaskSelection(transformerObject, "Transformer");
                        deviceArray.add(transformerObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            }
        });
    }

    private void getCapacitorData() {
        Args.getCapacitorParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("Status") != null && bundle.getString("EquipmentID") != null && capacitorObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        capacitorObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        capacitorObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            capacitorObject.addProperty("Location", Integer.parseInt(bundle.getString("Location", "1")));
                        } catch (Exception e) {
                            capacitorObject.addProperty("Location", 1);
                        }
                        try {
                            capacitorObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            capacitorObject.addProperty("Length", 0);
                        }
                        capacitorObject.addProperty("Status", bundle.getString("Status"));
                        capacitorObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        Args.addNSCTaskSelection(capacitorObject, "Capacitor");
                        deviceArray.add(capacitorObject);
                        sendData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            }
        });
    }

    private void getSpotLoadData() {
        Args.getSpotloadParameter().observe((LifecycleOwner) mainContext, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("PhaseType") != null && spotLoadObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        spotLoadObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        spotLoadObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            spotLoadObject.addProperty("Location", Integer.parseInt(bundle.getString("Location", "1")));
                        } catch (Exception e) {
                            spotLoadObject.addProperty("Location", 1);
                        }
                        spotLoadObject.addProperty("PhaseType", bundle.getString("PhaseType"));
                        if (bundle.getString("LoadValue") != null) {
                            spotLoadObject.addProperty("LoadValueType", bundle.getString("LoadValue"));
                        }
                        try {
                            spotLoadObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            spotLoadObject.addProperty("Length", 0);
                        }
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
                        Args.addNSCTaskSelection(spotLoadObject, "SpotLoad");
                        deviceArray.add(spotLoadObject);
                        sendData();
                        ListDataManager.clearData();
                        ListDataManager.clearDefaultData();
                    } else {
                        getSectionDeviceData();
                    }
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
            }
        });
    }

    private void getSectionDeviceData() {
        if (binding == null) {
            return;
        }
        if (phase != null && networkId != null && deviceNumber != null) {
            try {
                if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                    sectionData.addProperty("Username", prefManager.getUserName());
                    sectionData.addProperty("NetworkId", networkId);
                    sectionData.addProperty("SectionId", binding.sectionIdEdt.getText().toString().trim());
                } else {
                    sectionData.addProperty("Username", prefManager.getUserName());
                    sectionData.addProperty("SectionId", binding.sectionIdEdt.getText().toString().trim());
                    sectionData.addProperty("Phase", phase);
                    sectionData.addProperty("NetworkId", networkId);
                    sectionData.addProperty("FromNodeID", fromNodeId != null ? fromNodeId : "");
                    sectionData.addProperty("Mode", "Mobile");
                    sectionData.addProperty("CYMDBNET", prefManager.getDBName());
                    JsonArray latArray = new JsonArray();
                    JsonArray lonArray = new JsonArray();
                    try {
                        latArray.add(Double.parseDouble(fromX));
                        lonArray.add(Double.parseDouble(fromY));
                    } catch (Exception e) {
                        latArray.add(0);
                        latArray.add(0);
                    }
                    sectionData.add("X", latArray);
                    sectionData.add("Y", lonArray);
                }


                for (int i = 0; i < adapter.getItemCount(); i++) {
                    String title = (String) adapter.getPageTitle(i);
                    if (title == null) continue;
                    switch (title) {
                        case "Transformer":
                            getTransformerData();
                            break;
                        case "Fuse":
                            getFuseData();
                            break;
                        case "Breaker":
                            getBreakerData();
                            break;
                        case "Switch":
                            getSwitchData();
                            break;
                        case "SpotLoad By Phase":
                        case "SpotLoad Three Phase":
                        case "SpotLoad":
                            getSpotLoadData();
                            break;
                        case "Capacitor":
                            getCapacitorData();
                            break;
                        default:
                            Log.w("TabHandler", "Unhandled tab: " + title);
                            break;
                    }
                }
            } catch (Exception e) {
                Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
            }
        }
    }

    private void sendData() {
        if (insertDevices.size() == deviceArray.size()) {
            if (addDevice != null) {
                JsonObject jsonObject = new JsonObject();
                JsonObject jsonObject1 = new JsonObject();
                jsonObject1.add("Section", sectionData);
                jsonObject1.add("Device", deviceArray);
                JsonArray jsonArray = new JsonArray();
                jsonArray.add(jsonObject1);
                jsonObject.addProperty("application_id", prefManager.getApplicationID());
                jsonObject.addProperty("filename", prefManager.getFileName());
                jsonObject.add("Data", jsonArray);

                addDevice.addDevice("98", jsonObject);
                dismiss();
            }
        }
    }

    @Override
    public void OnCableDataReceived(String sectionID, String phase, String fromNodeId, String fromX, String fromY, String toNodeID, String toNodeX, String toNodeY, String location, String length, String DeviceTypeLine, String DeviceLineNumber) {
        this.location = location;
        this.length = length;
        this.fromNodeId = fromNodeId;
        this.fromX = fromX;
        this.fromY = fromY;

        if (binding == null) {
            return;
        }
        if (!phase.equals("None")) {
            this.phase = phase;
            switch (phase) {
                case "1":
                    binding.phaseA.setChecked(true);
                    binding.phaseB.setChecked(false);
                    binding.phaseC.setChecked(false);
                    break;
                case "2":
                    binding.phaseA.setChecked(false);
                    binding.phaseB.setChecked(true);
                    binding.phaseC.setChecked(false);
                    break;
                case "3":
                    binding.phaseA.setChecked(false);
                    binding.phaseB.setChecked(false);
                    binding.phaseC.setChecked(true);
                    break;
                case "4":
                    binding.phaseA.setChecked(true);
                    binding.phaseB.setChecked(true);
                    binding.phaseC.setChecked(false);
                    break;
                case "5":
                    binding.phaseA.setChecked(true);
                    binding.phaseB.setChecked(false);
                    binding.phaseC.setChecked(true);
                    break;
                case "6":
                    binding.phaseA.setChecked(false);
                    binding.phaseB.setChecked(true);
                    binding.phaseC.setChecked(true);
                    break;
                case "7":
                    binding.phaseA.setChecked(true);
                    binding.phaseB.setChecked(true);
                    binding.phaseC.setChecked(true);
                    break;
            }
        }
        if (!sectionID.equals("None")) {
            binding.sectionIdEdt.setText(sectionID);
        }
    }

    @Override
    public void onSectionData(String deviceType, String deviceNumber, String cableID) {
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
                Log.e("SpotLoadDatabase", "Error deleting CustomerData: " + e.getMessage(), e);
            }
        }).start();
        super.dismiss();
    }

    private void getConnectedDevices() {
        JsonObject jsonObject1 = new JsonObject();
        String sectionId = binding.sectionIdEdt.getText().toString().trim();
        if (sectionId.isEmpty()) {
            sectionId = deviceNumber;
        }
        jsonObject1.addProperty("DeviceNumber", sectionId);
        jsonObject1.addProperty("DeviceType", "40");
        jsonObject1.addProperty("UserType", "View");
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject1.addProperty("application_id", prefManager.getApplicationID());
            jsonObject1.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject1.addProperty("type", "ssxt");
            jsonObject1.addProperty("id", prefManager.getApplicationID());
        } else {
            jsonObject1.addProperty("CYMDBNET", prefManager.getDBName());
        }

        Retrofit retrofit = RetrofitClient.getClient(mainContext);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<FindDeviceModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTConnectedDevices(jsonObject1);
        }else {
            call = apiInterface.FindDevice(jsonObject1);
        }
        call.enqueue(new Callback<FindDeviceModel>() {
            @Override
            public void onResponse(@NonNull Call<FindDeviceModel> call, @NonNull Response<FindDeviceModel> response) {
                if (response.code() == 200 && response.body() != null) {
                    FindDeviceModel model = response.body();
                    if (model.getOutput() != null) {
                        boolean hasChanges = false;
                        for (FindDeviceModel.Output dev : model.getOutput()) {
                            String type = String.valueOf(dev.getDeviceType());
                            if (type == null || "Cable".equalsIgnoreCase(type) || "1".equals(type) || "Overhead".equalsIgnoreCase(type) || "2".equals(type) || "UnbalanceOverhead".equalsIgnoreCase(type) || "17".equals(type)) {
                                continue;
                            }
                            int locVal = 0;
                            try {
                                if (dev.getLocation() != null) {
                                    locVal = Integer.parseInt(String.valueOf(dev.getLocation()));
                                }
                            } catch (NumberFormatException ignored) {
                            }

                            if ("Breaker".equalsIgnoreCase(type) || "8".equals(type)) {
                                if (!adapter.hasFragmentWithTitle("Breaker")) {
                                    BreakerFragment breakerFragment = new BreakerFragment(mainContext, OverHeadMoreInfoDialog.this, networkId, voltage, dev.getDeviceNumber(), String.valueOf(dev.getDeviceType()));
                                    adapter.addFragment(breakerFragment, "Breaker");
                                    insertedDevices.put("Breaker", 8);
                                    hasChanges = true;
                                }
                            } else if ("ShuntCapacitor".equalsIgnoreCase(type) || "Capacitor".equalsIgnoreCase(type) || "17".equals(type)) {
                                if (!adapter.hasFragmentWithTitle("Capacitor")) {
                                    CapacitorFragment capacitorFragment = new CapacitorFragment(mainContext, OverHeadMoreInfoDialog.this, networkId, voltage, dev.getDeviceNumber(), String.valueOf(dev.getDeviceType()));
                                    adapter.addFragment(capacitorFragment, "Capacitor");
                                    insertedDevices.put("Capacitor", 17);
                                    hasChanges = true;
                                }
                            } else if ("Fuse".equalsIgnoreCase(type) || "14".equals(type)) {
                                if (!adapter.hasFragmentWithTitle("Fuse")) {
                                    FuseFragment fuseFragment = new FuseFragment(mainContext, OverHeadMoreInfoDialog.this, networkId, voltage, dev.getDeviceNumber(), String.valueOf(dev.getDeviceType()));
                                    adapter.addFragment(fuseFragment, "Fuse");
                                    insertedDevices.put("Fuse", 14);
                                    hasChanges = true;
                                }
                            } else if ("SpotLoad".equalsIgnoreCase(type) || "20".equals(type)) {
                                if (!adapter.hasFragmentWithTitle("SpotLoad Three Phase") && !adapter.hasFragmentWithTitle("SpotLoad By Phase")) {
                                    String ph = !TextUtils.isEmpty(phase) ? phase : "7";
                                    SpotLoadFragment spotLoadFragment = new SpotLoadFragment(mainContext, OverHeadMoreInfoDialog.this, networkId, voltage, dev.getDeviceNumber(), String.valueOf(dev.getDeviceType()));
                                    if ("7".equals(ph)) {
                                        adapter.addFragment(spotLoadFragment, "SpotLoad Three Phase");
                                        insertedDevices.put("SpotLoad", 20);
                                    } else {
                                        adapter.addFragment(spotLoadFragment, "SpotLoad By Phase");
                                        insertedDevices.put("SpotLoad By Phase", 20);
                                    }
                                    hasChanges = true;
                                }
                            } else if ("Switch".equalsIgnoreCase(type) || "13".equals(type)) {
                                if (!adapter.hasFragmentWithTitle("Switch")) {
                                    SwitchFragment switchFragment = new SwitchFragment(mainContext, OverHeadMoreInfoDialog.this, networkId, voltage, dev.getDeviceNumber(), String.valueOf(dev.getDeviceType()));
                                    adapter.addFragment(switchFragment, "Switch");
                                    insertedDevices.put("Switch", 13);
                                    hasChanges = true;
                                }
                            } else if ("Transformer".equalsIgnoreCase(type) || "5".equals(type)) {
                                if (!adapter.hasFragmentWithTitle("Transformer")) {
                                    TransformerFragment transformerFragment = new TransformerFragment(mainContext, OverHeadMoreInfoDialog.this, networkId, voltage, dev.getDeviceNumber(), String.valueOf(dev.getDeviceType()));
                                    adapter.addFragment(transformerFragment, "Transformer");
                                    insertedDevices.put("Transformer", 5);
                                    hasChanges = true;
                                }
                            }
                        }
                        if (hasChanges) {
                            viewPager.setAdapter(adapter);
                            adapter.notifyDataSetChanged();
                        }
                    }
                } else {
                    try {
                        if (response.errorBody() != null) {
                            Log.e("ConnectedDevices", "Server Error Response: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }


            @Override
            public void onFailure(@NonNull Call<FindDeviceModel> call, @NonNull Throwable t) {
                Log.d("ConnectedDevices", "failure: " + t.getLocalizedMessage());
            }
        });
    }
}
