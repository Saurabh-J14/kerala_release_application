package com.techlabs.apdcl.view.sxst;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.DefaultCustomer;
import com.techlabs.apdcl.Utils.ListDataManager;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.DataBase.Room.AppDatabase;
import com.techlabs.apdcl.Utils.UTMConverter;
import com.techlabs.apdcl.Utils.callback.AddDevice;
import com.techlabs.apdcl.adapters.FragmentAdapter;
import com.techlabs.apdcl.databinding.EditDeviceLayoutBinding;
import com.techlabs.apdcl.models.PhaseStatus;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.sxst.device.BreakerDialogFragment;
import com.techlabs.apdcl.view.sxst.device.CapacitorDialogFragment;
import com.techlabs.apdcl.view.sxst.device.FuseDialogFragment;
import com.techlabs.apdcl.view.sxst.device.SectionSXSTFragment;
import com.techlabs.apdcl.view.sxst.device.SpotLoadDialogFragment;
import com.techlabs.apdcl.view.sxst.device.SwitchDialogFragment;
import com.techlabs.apdcl.view.sxst.device.TransformerDialogFragment;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class SectionDeviceSXSTDialog extends Dialog {

    private final Context mainContext1;
    private final String networkId;
    private final String nodeId;
    private final String nodeIdX;
    private final String nodeIdY;
    private final String uploadId;
    private final String applicationId;
    private final String fileName;
    private String voltage;
    private JsonObject sectionData = new JsonObject();
    private JsonObject sectionObject1 = new JsonObject();
    private JsonObject breakerObject = new JsonObject();
    private JsonObject transformerObject = new JsonObject();
    private JsonObject fuseObject = new JsonObject();
    private JsonObject switchObject = new JsonObject();
    private JsonObject capacitorObject = new JsonObject();
    private JsonObject spotLoadObject = new JsonObject();
    private JsonArray deviceArray = new JsonArray();
    private EditDeviceLayoutBinding binding;
    private List<GeoPoint> newSectionGeoPointList = new ArrayList<>();
    private AddDevice addDevice;
    private FragmentAdapter adapter;
    private String phase;
    private int tabPosition;
    private PrefManager prefManager;
    private int connectPhase;

    public SectionDeviceSXSTDialog(@NonNull Context context1, List<GeoPoint> newSectionGeoPointList, String networkId, String nodeId, String nodeIdX, String nodeIdY, String voltage, String uploadId) {
        this(context1, newSectionGeoPointList, networkId, nodeId, nodeIdX, nodeIdY, voltage, uploadId, null, null);
    }

    public SectionDeviceSXSTDialog(@NonNull Context context1, List<GeoPoint> newSectionGeoPointList, String networkId, String nodeId, String nodeIdX, String nodeIdY, String voltage, String uploadId, String applicationId, String fileName) {
        super(context1);
        this.mainContext1 = context1;
        this.newSectionGeoPointList = newSectionGeoPointList;
        this.networkId = networkId;
        this.nodeId = nodeId;
        this.nodeIdX = nodeIdX;
        this.nodeIdY = nodeIdY;
        this.voltage = voltage;
        this.uploadId = uploadId;
        this.applicationId = applicationId;
        this.fileName = fileName;

        Args.sectionParameter.setValue(null);
        Args.transformerParameter.setValue(null);
        Args.breakerParameter.setValue(null);
        Args.switchParameter.setValue(null);
        Args.capacitorParameter.setValue(null);
        Args.fuseParameter.setValue(null);
        Args.spotloadParameter.setValue(null);
        Args.deviceNumberChanged.setValue(null);
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "NotifyDataSetChanged"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = EditDeviceLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Objects.requireNonNull(getWindow()).setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        View MainLayoutBackGround = getWindow().getDecorView().getRootView();
        MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_background));

        addDevice = (AddDevice) mainContext1;
        prefManager = new PrefManager(mainContext1);

        Args.deviceNumberChanged.observe((LifecycleOwner) mainContext1, deviceNumber -> {
            if (deviceNumber != null && binding != null && adapter != null) {
                boolean hasLineTab = adapter.getTitleList().contains("Cable")
                        || adapter.getTitleList().contains("OverheadLine")
                        || adapter.getTitleList().contains("OverheadLineUnbalanced")
                        || adapter.getTitleList().contains("Section");
                if (!hasLineTab) {
                    String prefix = "SEC_";
                    String suffix = deviceNumber.trim();
                    if (suffix.contains("_")) {
                        suffix = suffix.substring(suffix.indexOf("_") + 1);
                    }
                    String digits = suffix.replaceAll("\\D+", "");
                    if (!digits.isEmpty()) {
                        binding.sectionIdEdt.setText(prefix + digits);
                    } else {
                        binding.sectionIdEdt.setText(prefix);
                    }
                } else {
                    int currentItem = binding.viewPager.getCurrentItem();
                    CharSequence activeTitle = adapter.getPageTitle(currentItem);
                    if (activeTitle != null) {
                        String titleStr = activeTitle.toString();
                        if (titleStr.equalsIgnoreCase("Section")
                                || titleStr.equalsIgnoreCase("Cable")
                                || titleStr.equalsIgnoreCase("OverheadLine")
                                || titleStr.equalsIgnoreCase("OverheadLineUnbalanced")) {
                            binding.sectionIdEdt.setText(deviceNumber);
                        }
                    }
                }
            }
        });

        Args.getSectionTypeSelection().observe((LifecycleOwner) mainContext1, selectedType -> {
            if (binding != null && adapter != null) {
                boolean hasLineTab = adapter.getTitleList().contains("Cable")
                        || adapter.getTitleList().contains("OverheadLine")
                        || adapter.getTitleList().contains("OverheadLineUnbalanced")
                        || adapter.getTitleList().contains("Section");
                if (hasLineTab) {
                    String prefix = "CA_";
                    if (selectedType != null) {
                        if (selectedType.equalsIgnoreCase("Cable")) {
                            prefix = "CA_";
                        } else if (selectedType.equalsIgnoreCase("OverheadLine")) {
                            prefix = "OH_";
                        } else if (selectedType.equalsIgnoreCase("OverheadLineUnbalanced")) {
                            prefix = "UH_";
                        }
                    }
                    String currentText = binding.sectionIdEdt.getText().toString().trim();
                    if (currentText.startsWith("CA_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^CA_", prefix));
                    } else if (currentText.startsWith("OH_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^OH_", prefix));
                    } else if (currentText.startsWith("UH_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^UH_", prefix));
                    } else if (currentText.startsWith("UH_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^UH_", prefix));
                    } else {
                        if (currentText.startsWith("SEC_")) {
                            binding.sectionIdEdt.setText(currentText.replaceFirst("^SEC_", prefix));
                        } else if (currentText.startsWith("DT_")) {
                            binding.sectionIdEdt.setText(currentText.replaceFirst("^DT_", prefix));
                        } else if (currentText.startsWith("FS_")) {
                            binding.sectionIdEdt.setText(currentText.replaceFirst("^FS_", prefix));
                        } else if (!currentText.isEmpty()) {
                            binding.sectionIdEdt.setText(prefix + currentText);
                        } else {
                            binding.sectionIdEdt.setText(prefix);
                        }
                    }
                }
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext1)) {
            getPhaseStatus("CableInfo", nodeIdX, nodeIdY);
        } else {
            Snackbar.make(binding.getRoot(), mainContext1.getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAction("Retry", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    getPhaseStatus("CableInfo", nodeIdX, nodeIdY);
                }
            }).show();
        }

        binding.phaseA.setOnCheckedChangeListener((buttonView, chk) -> {
            if (chk) {
                CheckPhase();
            } else {
                if (binding.phaseB.isChecked() || binding.phaseC.isChecked()) {
                    CheckPhase();
                } else {
                    binding.phaseA.setChecked(true);
                    CheckPhase();
                }
            }
        });

        binding.phaseB.setOnCheckedChangeListener((buttonView, chk) -> {
            if (chk) {
                CheckPhase();
            } else {
                if (binding.phaseA.isChecked() || binding.phaseC.isChecked()) {
                    CheckPhase();
                } else {
                    binding.phaseB.setChecked(true);
                    CheckPhase();
                }
            }
        });

        binding.phaseC.setOnCheckedChangeListener((buttonView, chk) -> {
            if (chk) {
                CheckPhase();
            } else {
                if (binding.phaseA.isChecked() || binding.phaseB.isChecked()) {
                    CheckPhase();
                } else {
                    binding.phaseC.setChecked(true);
                    CheckPhase();
                }
            }
        });

        CheckPhase();

        binding.okbtn.setOnClickListener(v -> {
            for (int i = 0; i < adapter.getItemCount(); i++) {
                if (Objects.equals(adapter.getPageTitle(i), "Section")) {
                    Args.setSectionValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Transformer")) {
                    Args.setIsTransformerValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Fuse")) {
                    Args.setIsFuseValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Breaker")) {
                    Args.setISBreakerValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "Switch")) {
                    Args.setIsSwitchValidate(true);
                }else if (Objects.equals(adapter.getPageTitle(i), "Capacitor")) {
                    Args.setIsCapacitorValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad By Phase")) {
                    Args.setIsSpotloadValidate(true);
                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad Three Phase")) {
                    Args.setIsSpotloadValidate(true);
                }
            }
            if (binding != null) {
                checkDetails();
            }
        });

        binding.canclebtn.setOnClickListener(v -> {
            if (addDevice != null) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("isCancel", true);
                addDevice.addDevice("98", jsonObject);
                dismiss();
            }
            dismiss();
        });

        binding.viewPager.setVisibility(View.VISIBLE);
        binding.tablayout.setVisibility(View.VISIBLE);

        ViewPager2 viewPager = binding.viewPager;
        TabLayout tabLayout = binding.tablayout;

        SectionSXSTFragment sectionFragment = new SectionSXSTFragment();
        Bundle bundle = new Bundle();
        bundle.putString("Network", networkId);
        bundle.putString("voltage", voltage);
        bundle.putString("UploadId", uploadId);
        bundle.putString("ApplicationId", applicationId);
        bundle.putString("FileName", fileName);
        bundle.putParcelableArrayList("Coordinates", new ArrayList<>(newSectionGeoPointList));
        sectionFragment.setArguments(bundle);
        adapter = new FragmentAdapter((FragmentActivity) mainContext1);
        adapter.addFragment(sectionFragment, "Section");
        viewPager.requestLayout();
        adapter.notifyDataSetChanged();

        binding.viewPager.setAdapter(adapter);
        Args.setSectionValidate(true);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(adapter.getPageTitle(position));
        }).attach();

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(adapter.getPageTitle(position));
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    tabPosition = tab.getPosition();
                    boolean hasLineTab = adapter.getTitleList().contains("Cable")
                            || adapter.getTitleList().contains("OverheadLine")
                            || adapter.getTitleList().contains("OverheadLineUnbalanced")
                            || adapter.getTitleList().contains("Section");
                    if (!hasLineTab) {
                        String prefix = "SEC_";
                        String currentText = binding.sectionIdEdt.getText().toString().trim();
                        if (currentText.startsWith("CA_")) {
                            binding.sectionIdEdt.setText(currentText.replaceFirst("^CA_", prefix));
                        } else if (currentText.startsWith("OH_")) {
                            binding.sectionIdEdt.setText(currentText.replaceFirst("^OH_", prefix));
                        } else if (currentText.startsWith("UH_")) {
                            binding.sectionIdEdt.setText(currentText.replaceFirst("^UH_", prefix));
                        } else {
                            if (currentText.startsWith("SEC_")) {
                                binding.sectionIdEdt.setText(currentText.replaceFirst("^SEC_", prefix));
                            } else if (currentText.startsWith("DT_")) {
                                binding.sectionIdEdt.setText(currentText.replaceFirst("^DT_", prefix));
                            } else if (currentText.startsWith("FS_")) {
                                binding.sectionIdEdt.setText(currentText.replaceFirst("^FS_", prefix));
                            } else if (!currentText.isEmpty()) {
                                binding.sectionIdEdt.setText(prefix + currentText);
                            } else {
                                binding.sectionIdEdt.setText(prefix);
                            }
                        }
                    }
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
            PopupMenu popupMenu = new PopupMenu(mainContext1, v);
            popupMenu.getMenuInflater().inflate(R.menu.add_device_menu, popupMenu.getMenu());
            popupMenu.setForceShowIcon(true);

            if (!adapter.getTitleList().contains("Section") && adapter.getItemCount() == 1) {
                popupMenu.getMenu().getItem(0).setEnabled(false);
                popupMenu.getMenu().getItem(1).setEnabled(false);
                popupMenu.getMenu().getItem(2).setEnabled(false);
                popupMenu.getMenu().getItem(3).setEnabled(false);
            } else {
                popupMenu.getMenu().getItem(0).setEnabled(true);
                popupMenu.getMenu().getItem(1).setEnabled(true);
                popupMenu.getMenu().getItem(2).setEnabled(true);
                popupMenu.getMenu().getItem(3).setEnabled(true);
            }

            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @SuppressLint("NonConstantResourceId")
                @Override
                public boolean onMenuItemClick(MenuItem menuItem) {
                    switch (menuItem.getItemId()) {
                        case R.id.transformer_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "Transformer")) {
                                    menuItem.setChecked(!menuItem.isChecked());

                                    TransformerDialogFragment transformerDialogFragment = new TransformerDialogFragment(networkId, 0, voltage, uploadId, applicationId, fileName);
                                    adapter.addFragment(transformerDialogFragment, "Transformer");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsTransformerValidate(true);
                                }
                            } else {
                                if (adapter.getItemCount() < 1) {
                                    menuItem.setChecked(!menuItem.isChecked());

                                    TransformerDialogFragment transformerDialogFragment = new TransformerDialogFragment(networkId, -1, voltage, uploadId, applicationId, fileName);
                                    adapter.addFragment(transformerDialogFragment, "Transformer");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsTransformerValidate(true);
                                }
                            }
                            return true;

                        case R.id.fuse_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "Fuse")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new FuseDialogFragment(networkId, 0, voltage, uploadId, applicationId, fileName), "Fuse");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsFuseValidate(true);
                                }
                            } else {
                                if (adapter.getItemCount() < 1) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new FuseDialogFragment(networkId, -1, voltage, uploadId, applicationId, fileName), "Fuse");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsFuseValidate(true);
                                }
                            }

                            return true;

                        case R.id.breaker_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "Breaker")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new BreakerDialogFragment(networkId, 0, voltage, uploadId, applicationId, fileName), "Breaker");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setISBreakerValidate(true);
                                }
                            } else {
                                if (adapter.getItemCount() < 1) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new BreakerDialogFragment(networkId, -1, voltage, uploadId, applicationId, fileName), "Breaker");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setISBreakerValidate(true);

                                }
                            }

                            return true;

                        case R.id.switched_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "Switch")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new SwitchDialogFragment(networkId, 0, voltage, uploadId, applicationId, fileName), "Switch");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsSwitchValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 1) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new SwitchDialogFragment(networkId, -1, voltage, uploadId, applicationId, fileName), "Switch");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsSwitchValidate(true);

                                }
                            }
                            return true;

                        case R.id.byPhase:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getTitleList().contains("SpotLoad Three Phase")) {
                                    Snackbar.make(binding.getRoot(), "SpotLoad Three Phase is already selected. Please remove it first.", Snackbar.LENGTH_LONG).show();
                                    return true;
                                }
                                if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "SpotLoad By Phase")) {
                                     menuItem.setChecked(!menuItem.isChecked());
                                     adapter.addFragment(new SpotLoadDialogFragment("byPhase", phase, 0, uploadId, applicationId, fileName), "SpotLoad By Phase");
                                     binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsSpotloadValidate(true);
                                    Args.setPhaseValidate(phase);
                                }
                            } else {
                                if (adapter.getItemCount() < 1) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new SpotLoadDialogFragment("byPhase", phase, 0, uploadId, applicationId, fileName), "SpotLoad By Phase");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsSpotloadValidate(true);
                                    Args.setPhaseValidate(phase);
                                }
                            }
                            return true;

                        case R.id.threePhase:
                            if (connectPhase == 7) {
                                if (adapter.getTitleList().contains("Section")) {
                                    if (adapter.getTitleList().contains("SpotLoad By Phase")) {
                                        Snackbar.make(binding.getRoot(), "SpotLoad By Phase is already selected. Please remove it first.", Snackbar.LENGTH_LONG).show();
                                        return true;
                                    }
                                    if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "SpotLoad")) {
                                         menuItem.setChecked(!menuItem.isChecked());
                                         adapter.addFragment(new SpotLoadDialogFragment("ThreePhase", phase, 0, uploadId, applicationId, fileName), "SpotLoad Three Phase");
                                         binding.viewPager.setAdapter(adapter);
                                        viewPager.requestLayout();
                                        adapter.notifyDataSetChanged();
                                        Args.setIsSpotloadValidate(true);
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
                                    if (adapter.getItemCount() < 1) {
                                        menuItem.setChecked(!menuItem.isChecked());
                                        adapter.addFragment(new SpotLoadDialogFragment("ThreePhase", phase, 0, uploadId, applicationId, fileName), "SpotLoad Three Phase");
                                        binding.viewPager.setAdapter(adapter);
                                        viewPager.requestLayout();
                                        adapter.notifyDataSetChanged();
                                        Args.setIsSpotloadValidate(true);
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
                                }
                            } else {
                                Snackbar.make(binding.getRoot(), "Previously Device Installed By Phase", Snackbar.LENGTH_LONG).show();
                            }
                            return true;

                        case R.id.shunt_capacitor_menu:
                            if (adapter.getTitleList().contains("Section")) {
                                if (adapter.getItemCount() < 3 && !Objects.equals(adapter.getPageTitle(tabPosition), "Capacitor")) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new CapacitorDialogFragment(networkId, 0, voltage, uploadId), "Capacitor");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsCapacitorValidate(true);

                                }
                            } else {
                                if (adapter.getItemCount() < 1) {
                                    menuItem.setChecked(!menuItem.isChecked());
                                    adapter.addFragment(new CapacitorDialogFragment(networkId, -1, voltage, uploadId), "Capacitor");
                                    binding.viewPager.setAdapter(adapter);
                                    viewPager.requestLayout();
                                    adapter.notifyDataSetChanged();
                                    Args.setIsCapacitorValidate(true);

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
            boolean hasLineTab = adapter.getTitleList().contains("Cable")
                    || adapter.getTitleList().contains("OverheadLine")
                    || adapter.getTitleList().contains("OverheadLineUnbalanced")
                    || adapter.getTitleList().contains("Section");
            if (!hasLineTab) {
                String prefix = "SEC_";
                String currentText = binding.sectionIdEdt.getText().toString().trim();
                if (currentText.startsWith("CA_")) {
                    binding.sectionIdEdt.setText(currentText.replaceFirst("^CA_", prefix));
                } else if (currentText.startsWith("OH_")) {
                    binding.sectionIdEdt.setText(currentText.replaceFirst("^OH_", prefix));
                } else if (currentText.startsWith("UH_")) {
                    binding.sectionIdEdt.setText(currentText.replaceFirst("^UH_", prefix));
                } else {
                    if (currentText.startsWith("SEC_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^SEC_", prefix));
                    } else if (currentText.startsWith("DT_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^DT_", prefix));
                    } else if (currentText.startsWith("FS_")) {
                        binding.sectionIdEdt.setText(currentText.replaceFirst("^FS_", prefix));
                    } else if (!currentText.isEmpty()) {
                        binding.sectionIdEdt.setText(prefix + currentText);
                    } else {
                        binding.sectionIdEdt.setText(prefix);
                    }
                }
            }
            resetValidationFlagsForTitle(title);
        });

    }

    private void getPhaseStatus(String type, String nodeIdX, String nodeIdY) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("Type", type);
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")){
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        }else {
            jsonObject.addProperty("UploadId", uploadId);
        }
        jsonObject.addProperty("NodeX", nodeIdX);
        jsonObject.addProperty("NodeY", nodeIdY);
        Retrofit retrofit = RetrofitClient.getClient(mainContext1);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<PhaseStatus> call = apiInterface.checkSXSTPhase(jsonObject);
        call.enqueue(new Callback<PhaseStatus>() {
            @Override
            public void onResponse(@NonNull Call<PhaseStatus> call, @NonNull Response<PhaseStatus> response) {
                if (response.code() == 200) {
                    try {
                        PhaseStatus phaseStatus = response.body();
                        assert phaseStatus != null;
                        if (phaseStatus.getPhase() != null && !phaseStatus.getPhase().equalsIgnoreCase("null") && !phaseStatus.getPhase().isEmpty()) {
                            connectPhase = Integer.parseInt(phaseStatus.getPhase());
                            if (phaseStatus.getPhase().equalsIgnoreCase("1")) {
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(false);
                                binding.phaseC.setChecked(false);

                                binding.phaseB.setEnabled(false);
                                binding.phaseC.setEnabled(false);
                            } else if (phaseStatus.getPhase().equalsIgnoreCase("2")) {
                                binding.phaseA.setChecked(false);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(false);

                                binding.phaseA.setEnabled(false);
                                binding.phaseC.setEnabled(false);
                            } else if (phaseStatus.getPhase().equalsIgnoreCase("3")) {
                                binding.phaseA.setChecked(false);
                                binding.phaseB.setChecked(false);
                                binding.phaseC.setChecked(true);

                                binding.phaseA.setEnabled(false);
                                binding.phaseB.setEnabled(false);
                            } else if (phaseStatus.getPhase().equalsIgnoreCase("4")) {
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(false);

                                binding.phaseC.setEnabled(false);
                            } else if (phaseStatus.getPhase().equalsIgnoreCase("5")) {
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(false);
                                binding.phaseC.setChecked(true);

                                binding.phaseB.setEnabled(false);
                            } else if (phaseStatus.getPhase().equalsIgnoreCase("6")) {
                                binding.phaseA.setChecked(false);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(true);

                                binding.phaseA.setEnabled(false);
                            } else {
                                binding.phaseA.setChecked(true);
                                binding.phaseB.setChecked(true);
                                binding.phaseC.setChecked(true);
                            }
                        }
                    }catch (Exception e){
                        Log.d("Exception", "onResponse: "+e.getLocalizedMessage());
                    }
                } else {
                    Snackbar.make(binding.getRoot(), response.code() + " - " + mainContext1.getString(R.string.error_msg), Snackbar.LENGTH_LONG).setAction("Retry", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            getPhaseStatus(type, nodeIdX, nodeIdY);
                        }
                    }).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PhaseStatus> call, @NonNull Throwable t) {
                Snackbar.make(binding.getRoot(), mainContext1.getString(R.string.error_msg), Snackbar.LENGTH_LONG).setAction("Retry", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        getPhaseStatus(type, nodeIdX, nodeIdY);
                    }
                }).show();
            }
        });
    }

    @Override
    public void dismiss() {
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(mainContext1);
                database.customerDataDao().deleteAll();
                ListDataManager.clearData();
                ListDataManager.clearDefaultData();
            } catch (Exception e) {
                Log.e("SpotLoadDatabase", "Error deleting all CustomerData entries in SXST: " + e.getMessage(), e);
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
        boolean isCancel = false;
        View focusView = null;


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

            for (int i = 0; i < adapter.getItemCount(); i++) {
                if (Objects.equals(adapter.getPageTitle(i), "Section")) {
                    getSectionData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Transformer")) {
                    getTransformerData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Fuse")) {
                    getFuseData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Breaker")) {
                    getBreakerData();

                } else if (Objects.equals(adapter.getPageTitle(i), "Switch")) {
                    getSwitchData();

                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad By Phase")) {
                    getSpotLoadData();

                } else if (Objects.equals(adapter.getPageTitle(i), "SpotLoad Three Phase")) {
                    getSpotLoadData();
                } else {
                    getCapacitorData();

                }
            }

        } catch (Exception e) {
            Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
        }
    }

    private void getSectionData() {
        Args.getSectionParameter().observe((LifecycleOwner) mainContext1, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("CableID") != null && sectionObject1.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        sectionObject1.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        sectionObject1.addProperty("DeviceType", bundle.getString("DeviceType"));
                        sectionObject1.addProperty("Length", 0);
                        String devType = bundle.getString("DeviceType");
                        if ("Cable".equalsIgnoreCase(devType)) {
                            sectionObject1.addProperty("CableID", bundle.getString("CableID"));
                        } else {
                            sectionObject1.addProperty("LineID", bundle.getString("CableID"));
                        }
                        sectionObject1.addProperty("ConnectionStatus", "Connected");
                        sectionObject1.addProperty("Phase", phase);
                        sectionObject1.addProperty("NumberOfCableInParallel", 1);
                        sectionData.addProperty("DeviceType", bundle.getString("DeviceType"));
                        deviceArray.add(sectionObject1);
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
        Args.getBreakerParameter().observe((LifecycleOwner) mainContext1, bundle -> {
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
                        deviceArray.add(breakerObject);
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
        Args.getSwitchParameter().observe((LifecycleOwner) mainContext1, bundle -> {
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

                        switchObject.addProperty("ConnectionStatus", bundle.getString("ConnectionStatus"));
                        switchObject.addProperty("EquipmentId", bundle.getString("EquipmentId"));
                        deviceArray.add(switchObject);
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
        Args.getFuseParameter().observe((LifecycleOwner) mainContext1, bundle -> {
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

                        fuseObject.addProperty("Status", bundle.getString("Status"));
                        fuseObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        deviceArray.add(fuseObject);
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
        Args.getTransformerParameter().observe((LifecycleOwner) mainContext1, bundle -> {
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
                        transformerObject.addProperty("Status", bundle.getString("Status"));
                        transformerObject.addProperty("EquipmentID", bundle.getString("EquipmentID"));
                        transformerObject.addProperty("DTCName", bundle.getString("dtName"));
                        deviceArray.add(transformerObject);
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
        Args.getCapacitorParameter().observe((LifecycleOwner) mainContext1, bundle -> {
            if (bundle != null && bundle.getString("DeviceNumber") != null && bundle.getString("DeviceType") != null && bundle.getString("Location") != null && bundle.getString("ConnectionStatus") != null && bundle.getString("EquipmentId") != null && capacitorObject.isEmpty()) {
                try {
                    if (!sectionData.isEmpty()) {
                        capacitorObject.addProperty("DeviceNumber", bundle.getString("DeviceNumber"));
                        capacitorObject.addProperty("DeviceType", bundle.getString("DeviceType"));
                        try {
                            capacitorObject.addProperty("Length", Integer.parseInt(bundle.getString("Length", "0")));
                        } catch (Exception e) {
                            capacitorObject.addProperty("Length", 0);
                        }

                        capacitorObject.addProperty("EquipmentId", bundle.getString("EquipmentId"));
                        capacitorObject.addProperty("ConnectionStatus", bundle.getString("ConnectionStatus"));
                        capacitorObject.addProperty("Phase", !TextUtils.isEmpty(phase) ? phase : "7");
                        capacitorObject.addProperty("Location", bundle.getString("Location", "1"));
                        deviceArray.add(capacitorObject);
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
        Args.getSpotloadParameter().observe((LifecycleOwner) mainContext1, bundle -> {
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
            } else {
                if (binding != null) {
                    Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
                }
            }
        });

    }

    private void getSectionDeviceData() {
        if (phase != null && networkId != null && nodeId != null) {
            try {
                Bundle bundle = Args.getSectionParameter().getValue();
                boolean hasLineTab = adapter.getTitleList().contains("Cable")
                        || adapter.getTitleList().contains("OverheadLine")
                        || adapter.getTitleList().contains("OverheadLineUnbalanced")
                        || adapter.getTitleList().contains("Section");
                String currentSectionId = binding != null ? binding.sectionIdEdt.getText().toString().trim() : "";
                if (!hasLineTab && !TextUtils.isEmpty(currentSectionId)) {
                    String prefix = "SEC_";
                    if (currentSectionId.startsWith("CA_")) {
                        currentSectionId = currentSectionId.replaceFirst("^CA_", prefix);
                    } else if (currentSectionId.startsWith("OH_")) {
                        currentSectionId = currentSectionId.replaceFirst("^OH_", prefix);
                    } else if (currentSectionId.startsWith("UH_")) {
                        currentSectionId = currentSectionId.replaceFirst("^UH_", prefix);
                    } else {
                        if (currentSectionId.startsWith("SEC_")) {
                            currentSectionId = currentSectionId.replaceFirst("^SEC_", prefix);
                        } else if (currentSectionId.startsWith("DT_")) {
                            currentSectionId = currentSectionId.replaceFirst("^DT_", prefix);
                        } else if (currentSectionId.startsWith("FS_")) {
                            currentSectionId = currentSectionId.replaceFirst("^FS_", prefix);
                        } else {
                            currentSectionId = prefix + currentSectionId;
                        }
                    }
                    if (binding != null) {
                        binding.sectionIdEdt.setText(currentSectionId);
                    }
                }
                String fromNodeId = nodeId;
                if (TextUtils.isEmpty(fromNodeId)) {
                    if (newSectionGeoPointList != null && !newSectionGeoPointList.isEmpty()) {
                        GeoPoint firstPoint = newSectionGeoPointList.get(0);
                        UTMConverter.Result utm = UTMConverter.fromLatLon(firstPoint.getLatitude(), firstPoint.getLongitude());
                        fromNodeId = String.format(java.util.Locale.US, "%.3f_%.3f", utm.easting, utm.northing);
                    } else if (!TextUtils.isEmpty(nodeIdX) && !TextUtils.isEmpty(nodeIdY)) {
                        try {
                            double xVal = Double.parseDouble(nodeIdX);
                            double yVal = Double.parseDouble(nodeIdY);
                            if (Math.abs(xVal) <= 180.0 && Math.abs(yVal) <= 90.0) {
                                UTMConverter.Result utm = UTMConverter.fromLatLon(yVal, xVal);
                                fromNodeId = String.format(java.util.Locale.US, "%.3f_%.3f", utm.easting, utm.northing);
                            } else {
                                fromNodeId = nodeIdX + "_" + nodeIdY;
                            }
                        } catch (Exception e) {
                            fromNodeId = nodeIdX + "_" + nodeIdY;
                        }
                    }
                }
                sectionData.addProperty("Username", prefManager.getUserName());
                sectionData.addProperty("NetworkId", networkId);
                String defaultDeviceNumber = "";
                if (bundle != null) {
                    defaultDeviceNumber = bundle.getString("DeviceNumber");
                } else {
                    int currentItem = binding.viewPager.getCurrentItem();
                    CharSequence activeTitle = adapter.getPageTitle(currentItem);
                    if (activeTitle != null) {
                        String titleStr = activeTitle.toString();
                        if (titleStr.equalsIgnoreCase("Transformer")) {
                            Bundle b = Args.getTransformerParameter().getValue();
                            if (b != null) defaultDeviceNumber = b.getString("DeviceNumber");
                        } else if (titleStr.equalsIgnoreCase("Fuse")) {
                            Bundle b = Args.getFuseParameter().getValue();
                            if (b != null) defaultDeviceNumber = b.getString("DeviceNumber");
                        } else if (titleStr.equalsIgnoreCase("Breaker")) {
                            Bundle b = Args.getBreakerParameter().getValue();
                            if (b != null) defaultDeviceNumber = b.getString("DeviceNumber");
                        } else if (titleStr.equalsIgnoreCase("Switch")) {
                            Bundle b = Args.getSwitchParameter().getValue();
                            if (b != null) defaultDeviceNumber = b.getString("DeviceNumber");
                        } else if (titleStr.equalsIgnoreCase("Capacitor")) {
                            Bundle b = Args.getCapacitorParameter().getValue();
                            if (b != null) defaultDeviceNumber = b.getString("DeviceNumber");
                        }
                    }
                }
                sectionData.addProperty("SectionId", !TextUtils.isEmpty(currentSectionId) ? currentSectionId : defaultDeviceNumber);
                if (hasLineTab && bundle != null) {
                    sectionData.addProperty("DeviceType", bundle.getString("DeviceType"));
                }
                sectionData.addProperty("OwnerID", networkId);
                sectionData.addProperty("FromNodeID", fromNodeId);
                String toNodeId = nodeId;
                if (newSectionGeoPointList != null && !newSectionGeoPointList.isEmpty()) {
                    GeoPoint lastPoint = newSectionGeoPointList.get(newSectionGeoPointList.size() - 1);
                    UTMConverter.Result utm = UTMConverter.fromLatLon(lastPoint.getLatitude(), lastPoint.getLongitude());
                    toNodeId = String.format(java.util.Locale.US, "%.3f_%.3f", utm.easting, utm.northing);
                }
                sectionData.addProperty("ToNodeID", toNodeId);
                sectionData.addProperty("Phase", phase);
                JsonArray latArray = new JsonArray();
                JsonArray lonArray = new JsonArray();
                if (newSectionGeoPointList != null) {
                    for (int j = 0; j < newSectionGeoPointList.size(); j++) {
                        GeoPoint point = newSectionGeoPointList.get(j);
                        if (j == 0 && !TextUtils.isEmpty(nodeIdX) && !TextUtils.isEmpty(nodeIdY)) {
                            try {
                                double xVal = Double.parseDouble(nodeIdX);
                                double yVal = Double.parseDouble(nodeIdY);
                                if (Math.abs(xVal) <= 180.0 && Math.abs(yVal) <= 90.0) {
                                    UTMConverter.Result utm = UTMConverter.fromLatLon(yVal, xVal);
                                    latArray.add(utm.easting);
                                    lonArray.add(utm.northing);
                                } else {
                                    latArray.add(xVal);
                                    lonArray.add(yVal);
                                }
                            } catch (Exception e) {
                                double lat = point.getLatitude();
                                double lon = point.getLongitude();
                                UTMConverter.Result utm = UTMConverter.fromLatLon(lat, lon);
                                latArray.add(utm.easting);
                                lonArray.add(utm.northing);
                            }
                        } else {
                            double lat = point.getLatitude();
                            double lon = point.getLongitude();
                            UTMConverter.Result utm = UTMConverter.fromLatLon(lat, lon);
                            latArray.add(utm.easting);
                            lonArray.add(utm.northing);
                        }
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

                        case "Breaker":
                            getBreakerData();
                            break;

                        case "Switch":
                            getSwitchData();
                            break;

                        case "SpotLoad By Phase":
                            getSpotLoadData();
                            break;

                        case "SpotLoad Three Phase":
                            getSpotLoadData();
                            break;

                        case "Capacitor":
                            getCapacitorData();
                            break;

                        default:
                            Log.w("TabHandler", "Unhandled tab title: " + title);
                            break;
                    }
                }
            } catch (Exception e) {
                Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
            }
        } else {
            Snackbar.make(binding.getRoot(), "Some Required Field Empty!", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void sendData() {
        if (adapter.getItemCount() == deviceArray.size()) {
            try {
                String sectionId = sectionData.has("SectionId") ? sectionData.get("SectionId").getAsString() : "";
                boolean hasLineTab = adapter.getTitleList().contains("Cable")
                        || adapter.getTitleList().contains("OverheadLine")
                        || adapter.getTitleList().contains("OverheadLineUnbalanced")
                        || adapter.getTitleList().contains("Section");
                if (!hasLineTab && !TextUtils.isEmpty(sectionId)) {
                    String prefix = "SEC_";
                    if (sectionId.startsWith("CA_")) {
                        sectionId = sectionId.replaceFirst("^CA_", prefix);
                    } else if (sectionId.startsWith("OH_")) {
                        sectionId = sectionId.replaceFirst("^OH_", prefix);
                    } else if (sectionId.startsWith("UH_")) {
                        sectionId = sectionId.replaceFirst("^UH_", prefix);
                    } else {
                        if (sectionId.startsWith("SEC_")) {
                            sectionId = sectionId.replaceFirst("^SEC_", prefix);
                        } else if (sectionId.startsWith("DT_")) {
                            sectionId = sectionId.replaceFirst("^DT_", prefix);
                        } else if (sectionId.startsWith("FS_")) {
                            sectionId = sectionId.replaceFirst("^FS_", prefix);
                        } else {
                            sectionId = prefix + sectionId;
                        }
                    }
                    sectionData.addProperty("SectionId", sectionId);
                    if (binding != null) {
                        binding.sectionIdEdt.setText(sectionId);
                    }
                }
                if (sectionData.has("X") && sectionData.has("Y")) {
                    JsonArray xArray = sectionData.getAsJsonArray("X");
                    JsonArray yArray = sectionData.getAsJsonArray("Y");
                    if (xArray != null && yArray != null && xArray.size() == yArray.size()) {
                        JsonArray newX = new JsonArray();
                        JsonArray newY = new JsonArray();
                        for (int i = 0; i < xArray.size(); i++) {
                            newX.add(xArray.get(i));
                            newY.add(yArray.get(i));
                        }
                        sectionData.add("X", newX);
                        sectionData.add("Y", newY);
                    }
                }
            } catch (Exception e) {
                Log.d("UTM", "Failed to enforce UTM in sendData: " + e.getLocalizedMessage());
            }
            JsonObject jsonObject = new JsonObject();
            JsonObject jsonObject1 = new JsonObject();
            jsonObject1.add("Section", sectionData);
            jsonObject1.add("Device", deviceArray);
            JsonArray jsonArray = new JsonArray();
            jsonArray.add(jsonObject1);
            if (!TextUtils.isEmpty(applicationId)) {
                jsonObject.addProperty("application_id", applicationId);
                jsonObject.addProperty("filename", fileName);
            } else {
                jsonObject.addProperty("id", uploadId);
            }
            jsonObject.add("Data", jsonArray);
            if (addDevice != null) {
                try {
                    addDevice.addDevice("98", jsonObject);
                } finally {
                    dismiss();
                }
            }
        } else {
            if (binding != null) {
                Snackbar.make(binding.getRoot(), "All filed are required!", Snackbar.LENGTH_LONG).show();
            }
            getPhase();
        }
    }

    private void CheckPhase() {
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
        Args.setPhaseValidate(phase);
    }

    private void resetValidationFlagsForTitle(String title) {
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

}
